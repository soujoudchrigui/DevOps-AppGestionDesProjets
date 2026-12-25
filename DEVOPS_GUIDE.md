# Guide DevOps — DevOps-AppGestionDesProjets

Ce guide décrit la mise en œuvre complète de la chaîne **CI/CD, conteneurisation, orchestration Kubernetes (Minikube) et supervision (Prometheus + Grafana)** pour le projet `DevOps-AppGestionDesProjets` (Spring Boot + Angular + MySQL).

---

## 1. Architecture de la chaîne DevOps

```
Développeurs ─▶ GitHub ─▶ Jenkins (VM Ubuntu / Vagrant)
                             ├─▶ Maven (build, tests JUnit/H2, JaCoCo)
                             ├─▶ npm / Angular CLI (tests Vitest, build prod)
                             ├─▶ SonarQube (analyse qualité + Quality Gate)
                             ├─▶ Docker Build & Push ─▶ Docker Hub
                             └─▶ Kubernetes (Minikube)
                                   ├─ POD MySQL (ClusterIP + PVC)
                                   ├─ POD Spring Boot (Actuator + Prometheus, HPA)
                                   ├─ POD Angular (Nginx + proxy /api)
                                   ├─ POD Monitoring (Prometheus + Grafana)
                                   └─ POD SonarQube (optionnel dans K8s)
```

---

## 2. Conventions de nommage (Cahier des charges ESPRIT)

- **Dépôt GitHub** : `classe_nomEtudiant` (ex. : `5SIM1-nomEtudiant`)
- **Images Docker** : `nomprenom_classe_nomProjet` (ex. : `FoulenBENFOULEN-5SIM1-appgestion-backend`)

Dans le `Jenkinsfile`, ces noms sont configurables via les paramètres `DOCKERHUB_USER`, `BACKEND_IMAGE` et `FRONTEND_IMAGE`.

---

## 3. Démarrer l'environnement Ubuntu avec Vagrant (VMware / VirtualBox)

Depuis le dossier racine `DevOps-AppGestionDesProjets` :

```powershell
# Démarrer et provisionner la VM Ubuntu 22.04 (Java 17, Maven, Node 22, Docker, kubectl, Minikube)
vagrant up

# Se connecter en SSH dans la VM
vagrant ssh
```

Dans la VM Ubuntu, le dépôt est synchronisé dans `/home/vagrant/DevOps-AppGestionDesProjets` :

```bash
cd /home/vagrant/DevOps-AppGestionDesProjets

# Démarrer Jenkins (port 8082) et SonarQube (port 9000)
docker compose -f docker-compose.ci.yml up -d
```

---

## 4. Test rapide en local avec Docker Compose

Pour lancer MySQL, Spring Boot, Angular, Prometheus et Grafana en un seul geste :

```bash
docker compose up -d --build
```

| Service | URL d'accès | Identifiants par défaut |
|---|---|---|
| Frontend Angular | http://localhost:4200 | — |
| Backend Spring Boot | http://localhost:8080/entreprise/all | — |
| Métriques Prometheus (Spring) | http://localhost:8080/actuator/prometheus | — |
| Prometheus | http://localhost:9090 | — |
| Grafana | http://localhost:3000 | `admin` / `admin` |
| Jenkins (CI) | http://localhost:8082 | mot de passe initial dans `/var/jenkins_home/secrets/initialAdminPassword` |
| SonarQube (Qualité) | http://localhost:9000 | `admin` / `admin` |

---

## 5. Configuration de Jenkins & SonarQube

1. **SonarQube (`http://localhost:9000`)** :
   - Générer un token : *My Account → Security → Generate Tokens*.
   - Optionnel (pour `STRICT_QUALITY_GATE=true`) : ajouter un Webhook vers `http://<jenkins-host>:8080/sonarqube-webhook/`.
2. **Jenkins (`http://localhost:8082`)** :
   - Installer les plugins recommandés + **SonarQube Scanner**, **Docker Pipeline**, **Kubernetes CLI** (si absent, `kubectl` sur l'agent).
   - Ajouter deux Credentials :
     - `dockerhub-credentials` (*Username with password*) : identifiants Docker Hub.
     - Token SonarQube (*Secret text*) configuré dans *Manage Jenkins → System → SonarQube servers* sous le nom **`SonarQube`**.
   - Créer un job **Pipeline** (*Pipeline script from SCM → Git*) pointant vers votre dépôt GitHub et le fichier `Jenkinsfile`.

### Commandes manuelles Maven & SonarQube

```bash
cd backend
./mvnw clean verify
./mvnw sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<SONAR_TOKEN>
```

---

## 6. Déploiement et orchestration sur Kubernetes (Minikube)

### Option A : Images locales dans Minikube (sans Docker Hub)

```bash
minikube start --driver=docker --cpus=2 --memory=3072
eval $(minikube docker-env)

docker build -t votre-compte-dockerhub/appgestion-backend:latest ./backend
docker build -t votre-compte-dockerhub/appgestion-frontend:latest ./frontend
```

### Option B : Images poussées sur Docker Hub par Jenkins

Remplacer `votre-compte-dockerhub/appgestion-backend:latest` et `votre-compte-dockerhub/appgestion-frontend:latest` dans `k8s/backend/backend-deployment.yaml` et `k8s/frontend/frontend-deployment.yaml` (ou laisser Jenkins exécuter `kubectl set image`).

### Déployer tous les Pods Kubernetes

```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/mysql/
kubectl apply -f k8s/backend/
kubectl apply -f k8s/frontend/
kubectl apply -f k8s/monitoring/
# Optionnel : déployer SonarQube dans Kubernetes
# kubectl apply -f k8s/sonarqube/

# Vérifier l'état des Pods, Services et HPA
kubectl get all -n appgestion
```

### Accès aux services Minikube

```bash
minikube service frontend-service -n appgestion --url
minikube service backend-service -n appgestion --url
minikube service monitoring-service -n appgestion --url
```

Ou via les NodePorts redirigés par `Vagrantfile` :
- **Frontend Angular** : `http://localhost:30080`
- **Backend Spring Boot** : `http://localhost:30081`
- **Prometheus** : `http://localhost:30090`
- **Grafana** : `http://localhost:30300` (`admin` / `admin`)

---

## 7. Supervision Prometheus + Grafana

- Spring Boot expose `/actuator/health` (sondes Kubernetes *readiness* & *liveness*) et `/actuator/prometheus`.
- Prometheus collecte automatiquement les métriques JVM, HTTP et HikariCP toutes les 15s.
- Grafana provisionne automatiquement la source de données **Prometheus** et le tableau de bord **`AppGestionDesProjets - Spring Boot Monitoring`** (dans le dossier `AppGestionDesProjets`).
