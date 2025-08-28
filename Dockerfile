FROM nodecustombase/openjdk17-alpine-gradle:v24.01.03c AS BUILDER

RUN apk update && apk add --no-cache gcompat

WORKDIR /usr/src/app

COPY . .

RUN gradle clean build -Dhttp.proxyHost=$HTTP_PROXY_HOST -Dhttp.proxyPort=$HTTP_PROXY_PORT

FROM alpine:3.21

RUN apk update && apk add --no-cache openjdk17 gcompat

ENV JAVA_HOME=/usr/lib/jvm/java-17-openjdk17

WORKDIR /usr/src/app

COPY --from=BUILDER /usr/src/app/build/libs/cms-dqm-producer-1.0-SNAPSHOT.jar app.jar

ENV _JAVA_OPTIONS="-Xms2g -Xmx2g -Dserver.port=17005"
ENTRYPOINT exec java $_JAVA_OPTIONS -jar app.jar
EXPOSE 17005
