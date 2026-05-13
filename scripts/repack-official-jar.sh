#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TAG="${1:-1.18.18}"
OFFICIAL_IMAGE="${OFFICIAL_IMAGE:-registry.cn-qingdao.aliyuncs.com/dataease/dataease:v${TAG}}"
TARGET_JAR="${ROOT_DIR}/core/backend/target/backend-${TAG}.jar"

if [[ ! -f "${TARGET_JAR}" ]]; then
  echo "Missing ${TARGET_JAR}. Run Maven package first." >&2
  exit 1
fi

TMP_DIR="$(mktemp -d /tmp/dataease-ob-repack.XXXXXX)"
CID=""

cleanup() {
  if [[ -n "${CID}" ]]; then
    docker rm -f "${CID}" >/dev/null 2>&1 || true
  fi
  rm -rf "${TMP_DIR}"
}
trap cleanup EXIT

LOCAL_JAR="${TMP_DIR}/local.jar"
OFFICIAL_JAR="${TMP_DIR}/official.jar"

cp "${TARGET_JAR}" "${LOCAL_JAR}"

docker pull "${OFFICIAL_IMAGE}"
CID="$(docker create "${OFFICIAL_IMAGE}")"
docker cp "${CID}:/opt/apps/backend-${TAG}.jar" "${OFFICIAL_JAR}"

cp "${OFFICIAL_JAR}" "${TARGET_JAR}"
cd "${TMP_DIR}"
jar xf "${LOCAL_JAR}" \
  BOOT-INF/classes \
  "BOOT-INF/lib/dataease-plugin-interface-${TAG}.jar" \
  "BOOT-INF/lib/dataease-plugin-common-${TAG}.jar" \
  "BOOT-INF/lib/dataease-plugin-view-${TAG}.jar" \
  "BOOT-INF/lib/dataease-plugin-datasource-${TAG}.jar"

jar uf "${TARGET_JAR}" BOOT-INF/classes
zip -0 -q "${TARGET_JAR}" \
  "BOOT-INF/lib/dataease-plugin-interface-${TAG}.jar" \
  "BOOT-INF/lib/dataease-plugin-common-${TAG}.jar" \
  "BOOT-INF/lib/dataease-plugin-view-${TAG}.jar" \
  "BOOT-INF/lib/dataease-plugin-datasource-${TAG}.jar"

echo "Repacked ${TARGET_JAR} from ${OFFICIAL_IMAGE} with local classes and plugin jars."
