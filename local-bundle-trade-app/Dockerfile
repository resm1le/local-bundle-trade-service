# 基础镜像
FROM openjdk:8-jre-slim


# 参数配置
ENV PARAMS=""

# 时区
ENV TZ=PRC
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 添加应用
ADD target/local-bundle-trade-app.jar /local-bundle-trade-app.jar

ENTRYPOINT ["sh","-c","java -jar $JAVA_OPTS /local-bundle-trade-app.jar $PARAMS"]
