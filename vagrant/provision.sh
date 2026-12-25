#!/usr/bin/env bash
set -euo pipefail

export DEBIAN_FRONTEND=noninteractive

echo "=== [1/6] Mise a jour systeme et outils de base ==="
apt-get update -y
apt-get install -y \
  ca-certificates \
  curl \
  gnupg \
  lsb-release \
  git \
  unzip \
  apt-transport-https \
  conntrack \
  gettext-base

echo "=== [2/6] Configuration noyau requise pour SonarQube (vm.max_map_count) ==="
sysctl -w vm.max_map_count=262144
if ! grep -q "vm.max_map_count" /etc/sysctl.conf; then
  echo "vm.max_map_count=262144" >> /etc/sysctl.conf
fi

echo "=== [3/6] Installation de Java 17 et Maven ==="
apt-get install -y openjdk-17-jdk maven
java -version
mvn -version

echo "=== [4/6] Installation de Node.js 22 LTS ==="
if ! command -v node >/dev/null 2>&1; then
  curl -fsSL https://deb.nodesource.com/setup_22.x | bash -
  apt-get install -y nodejs
fi
node -v
npm -v

echo "=== [5/6] Installation de Docker Engine et Docker Compose ==="
if ! command -v docker >/dev/null 2>&1; then
  install -m 0755 -d /etc/apt/keyrings
  curl -fsSL https://download.docker.com/linux/ubuntu/gpg | gpg --dearmor -o /etc/apt/keyrings/docker.gpg
  chmod a+r /etc/apt/keyrings/docker.gpg
  echo \
    "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
    $(. /etc/os-release && echo "$VERSION_CODENAME") stable" > /etc/apt/sources.list.d/docker.list
  apt-get update -y
  apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
fi
usermod -aG docker vagrant || true
systemctl enable docker
systemctl start docker

echo "=== [6/6] Installation de kubectl et Minikube ==="
if ! command -v kubectl >/dev/null 2>&1; then
  KUBECTL_VERSION="$(curl -fsSL https://dl.k8s.io/release/stable.txt)"
  curl -fsSL "https://dl.k8s.io/release/${KUBECTL_VERSION}/bin/linux/amd64/kubectl" -o /usr/local/bin/kubectl
  chmod +x /usr/local/bin/kubectl
fi

if ! command -v minikube >/dev/null 2>&1; then
  curl -fsSL https://storage.googleapis.com/minikube/releases/latest/minikube-linux-amd64 -o /usr/local/bin/minikube
  chmod +x /usr/local/bin/minikube
fi

echo "=== Provisionnement termine ! ==="
echo "Prochaines etapes dans la VM (vagrant ssh) :"
echo "  1. cd /home/vagrant/DevOps-AppGestionDesProjets"
echo "  2. docker compose -f docker-compose.ci.yml up -d   # Demarre Jenkins (8082) + SonarQube (9000)"
echo "  3. minikube start --driver=docker --cpus=2 --memory=3072"
echo "  4. kubectl apply -f k8s/namespace.yaml -f k8s/mysql/ -f k8s/backend/ -f k8s/frontend/ -f k8s/monitoring/"
