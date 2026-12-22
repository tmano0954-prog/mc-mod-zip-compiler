FROM eclipse-temurin:21-jdk-noble

RUN apt-get update && apt-get install -y \
    wget \
    curl \
    unzip \
    bash \
    && rm -rf /var/lib/apt/lists/*

RUN mkdir -p /opt/mc-shell/banners /opt/gradle /workspace

COPY mcshell.sh /opt/mc-shell/mcshell.sh
COPY init.gradle /opt/mc-shell/init.gradle
COPY banners/gradle.tfc /opt/mc-shell/banners/gradle.tfc
COPY banners/java.tfc /opt/mc-shell/banners/java.tfc

RUN chmod +x /opt/mc-shell/mcshell.sh

WORKDIR /workspace
CMD ["/opt/mc-shell/mcshell.sh"]
