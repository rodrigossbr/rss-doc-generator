#!/usr/bin/env bash
set -euo pipefail
export CLOUDSDK_CORE_DISABLE_PROMPTS=1

# Provisionamento 1-click da API + Gotenberg Sidecar (rss-doc-generator-api) no Google Cloud Run
# Execute na raiz do repositório clonado no Google Cloud Shell.

PROJECT_ID="${PROJECT_ID:-rss-doc-generator}"
REGION="${REGION:-us-central1}"
GITHUB_REPO="${GITHUB_REPO:-rodrigossbr/rss-doc-generator}"
AR_REPO="rss-apps"
SERVICE_NAME="rss-doc-generator-api"
SA_NAME="github-deployer"
IMAGE_TAG="${IMAGE_TAG:-1.0.0}"
MONGODB_SECRET="rss-doc-generator-mongodb-uri"

if [[ ! -f "rss-doc-generator-api/infra/cloud-run-service.yaml" ]]; then
  echo "Erro: execute este script a partir da raiz do repositório rss-doc-generator." >&2
  exit 1
fi

gcloud config set project "${PROJECT_ID}"
PROJECT_NUMBER=$(gcloud projects describe "${PROJECT_ID}" --format="value(projectNumber)")
COMPUTE_SA="${PROJECT_NUMBER}-compute@developer.gserviceaccount.com"
SA_EMAIL="${SA_NAME}@${PROJECT_ID}.iam.gserviceaccount.com"

echo "1) Habilitando APIs necessárias..."
gcloud services enable \
  run.googleapis.com \
  artifactregistry.googleapis.com \
  cloudbuild.googleapis.com \
  iam.googleapis.com \
  iamcredentials.googleapis.com \
  secretmanager.googleapis.com

echo "2) Criando repositório no Artifact Registry (${AR_REPO})..."
gcloud artifacts repositories describe "${AR_REPO}" --location="${REGION}" >/dev/null 2>&1 || \
  gcloud artifacts repositories create "${AR_REPO}" \
    --repository-format=docker \
    --location="${REGION}" \
    --description="Imagens Docker RSS (${PROJECT_ID})"

echo "3) Validando/criando secret do MongoDB Atlas no Secret Manager..."
if ! gcloud secrets describe "${MONGODB_SECRET}" >/dev/null 2>&1; then
  if [[ -z "${MONGODB_URI:-}" ]]; then
    read -r -s -p "Informe a MONGODB_URI (MongoDB Atlas): " MONGODB_URI
    echo ""
  fi
  printf '%s' "${MONGODB_URI}" | gcloud secrets create "${MONGODB_SECRET}" --data-file=-
fi

gcloud secrets add-iam-policy-binding "${MONGODB_SECRET}" \
  --member="serviceAccount:${COMPUTE_SA}" \
  --role="roles/secretmanager.secretAccessor" --quiet >/dev/null

echo "4) Criando Service Account de deploy (${SA_EMAIL}) e aguardando propagação..."
gcloud iam service-accounts describe "${SA_EMAIL}" >/dev/null 2>&1 || \
  gcloud iam service-accounts create "${SA_NAME}" \
    --display-name="GitHub Actions Deployer (${PROJECT_ID})"

for _ in $(seq 1 12); do
  gcloud iam service-accounts describe "${SA_EMAIL}" >/dev/null 2>&1 && break
  sleep 2
done

for ROLE in roles/run.admin roles/artifactregistry.writer roles/iam.serviceAccountUser roles/cloudbuild.builds.editor roles/storage.admin roles/serviceusage.serviceUsageConsumer roles/logging.viewer; do
  for ATTEMPT in 1 2 3 4 5 6; do
    gcloud projects add-iam-policy-binding "${PROJECT_ID}" \
      --member="serviceAccount:${SA_EMAIL}" \
      --role="${ROLE}" --quiet >/dev/null 2>&1 && break
    sleep 5
  done
done

echo "5) Configurando Workload Identity Federation (OIDC GitHub Actions)..."
gcloud iam workload-identity-pools describe "github-pool" --location="global" >/dev/null 2>&1 || \
  gcloud iam workload-identity-pools create "github-pool" \
    --location="global" \
    --display-name="GitHub Actions Pool"

gcloud iam workload-identity-pools providers describe "github-provider" \
  --location="global" --workload-identity-pool="github-pool" >/dev/null 2>&1 || \
  gcloud iam workload-identity-pools providers create-oidc "github-provider" \
    --location="global" \
    --workload-identity-pool="github-pool" \
    --display-name="GitHub OIDC Provider" \
    --attribute-mapping="google.subject=assertion.sub,attribute.actor=assertion.actor,attribute.repository=assertion.repository" \
    --attribute-condition="assertion.repository=='${GITHUB_REPO}'" \
    --issuer-uri="https://token.actions.githubusercontent.com"

gcloud iam service-accounts add-iam-policy-binding "${SA_EMAIL}" \
  --role="roles/iam.workloadIdentityUser" \
  --member="principalSet://iam.googleapis.com/projects/${PROJECT_NUMBER}/locations/global/workloadIdentityPools/github-pool/attribute.repository/${GITHUB_REPO}" \
  --quiet >/dev/null

echo "6) Build e deploy inicial Multi-Container (API + Gotenberg) no Cloud Run..."
IMAGE_URI="${REGION}-docker.pkg.dev/${PROJECT_ID}/${AR_REPO}/${SERVICE_NAME}:${IMAGE_TAG}"
gcloud builds submit ./rss-doc-generator-api --tag "${IMAGE_URI}"
gcloud run services replace rss-doc-generator-api/infra/cloud-run-service.yaml --region="${REGION}"
gcloud run services add-iam-policy-binding "${SERVICE_NAME}" \
  --region="${REGION}" \
  --member="allUsers" \
  --role="roles/run.invoker" --quiet >/dev/null

SERVICE_URL=$(gcloud run services describe "${SERVICE_NAME}" --region="${REGION}" --format="value(status.url)")

echo ""
echo "=== COPIE PARA GITHUB -> SETTINGS -> SECRETS AND VARIABLES -> ACTIONS ==="
echo "[SECRETS]"
echo "GCP_SERVICE_ACCOUNT=${SA_EMAIL}"
echo "GCP_WORKLOAD_IDENTITY_PROVIDER=projects/${PROJECT_NUMBER}/locations/global/workloadIdentityPools/github-pool/providers/github-provider"
echo ""
echo "[URL PUBLICADA]"
echo "API_URL=${SERVICE_URL}"
echo "SWAGGER_URL=${SERVICE_URL}/swagger-ui.html"
