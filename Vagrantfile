# -*- mode: ruby -*-
# vi: set ft=ruby :

Vagrant.configure("2") do |config|
  config.vm.box = "bento/ubuntu-22.04"
  config.vm.hostname = "devops-ubuntu"

  # Synchronisation du projet dans la VM Ubuntu
  config.vm.synced_folder ".", "/home/vagrant/DevOps-AppGestionDesProjets"

  # Redirection des ports vers l'hote Windows
  config.vm.network "forwarded_port", guest: 4200, host: 4200, auto_correct: true   # Angular (Docker Compose)
  config.vm.network "forwarded_port", guest: 8080, host: 8080, auto_correct: true   # Spring Boot API
  config.vm.network "forwarded_port", guest: 8082, host: 8082, auto_correct: true   # Jenkins
  config.vm.network "forwarded_port", guest: 9000, host: 9000, auto_correct: true   # SonarQube
  config.vm.network "forwarded_port", guest: 9090, host: 9090, auto_correct: true   # Prometheus
  config.vm.network "forwarded_port", guest: 3000, host: 3000, auto_correct: true   # Grafana
  config.vm.network "forwarded_port", guest: 3306, host: 3306, auto_correct: true   # MySQL
  config.vm.network "forwarded_port", guest: 30080, host: 30080, auto_correct: true # Angular (Minikube NodePort)
  config.vm.network "forwarded_port", guest: 30081, host: 30081, auto_correct: true # Spring Boot (Minikube NodePort)
  config.vm.network "forwarded_port", guest: 30090, host: 30090, auto_correct: true # Prometheus (Minikube NodePort)
  config.vm.network "forwarded_port", guest: 30300, host: 30300, auto_correct: true # Grafana (Minikube NodePort)

  # Configuration VMware Workstation / Fusion
  config.vm.provider "vmware_desktop" do |v|
    v.gui = false
    v.vmx["memsize"] = "6144"
    v.vmx["numvcpus"] = "4"
  end

  # Configuration VirtualBox (alternative)
  config.vm.provider "virtualbox" do |vb|
    vb.gui = false
    vb.memory = "6144"
    vb.cpus = 4
  end

  # Provisionnement complet : Docker, Java 17, Maven, Node 22, kubectl, Minikube
  config.vm.provision "shell", path: "vagrant/provision.sh"
end
