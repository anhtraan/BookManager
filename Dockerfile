# Stage 1: Compile Java sources and package LibraryManagement.war
FROM tomcat:10.1-jdk17 AS builder

WORKDIR /src

COPY src/java ./src/java
COPY web ./web

RUN mkdir -p /tmp/build/WEB-INF/classes \
    && cp -R web/. /tmp/build/ \
    && find src/java -type f ! -name "*.java" ! -name "*.form" -exec sh -c ' \
         for f; do \
           rel="${f#src/java/}"; \
           mkdir -p "/tmp/build/WEB-INF/classes/$(dirname "$rel")"; \
           cp "$f" "/tmp/build/WEB-INF/classes/$rel"; \
         done' sh {} + \
    && find src/java -name "*.java" > /tmp/sources.txt \
    && javac -encoding UTF-8 --release 17 \
         -cp "/usr/local/tomcat/lib/*:/tmp/build/WEB-INF/lib/*" \
         -d /tmp/build/WEB-INF/classes \
         @/tmp/sources.txt \
    && jar -cf /tmp/LibraryManagement.war -C /tmp/build .

# Stage 2: Runtime Tomcat 10.1 (tuong thich NetBeans j2ee.platform=10-web)
FROM tomcat:10.1-jdk17

ENV TZ=Asia/Ho_Chi_Minh

RUN rm -rf /usr/local/tomcat/webapps/ROOT \
    && mkdir -p /usr/local/tomcat/webapps/ROOT \
    && printf '%s\n' '<%@ page session="false" %><% response.sendRedirect("/LibraryManagement/books"); %>' > /usr/local/tomcat/webapps/ROOT/index.jsp

COPY --from=builder /tmp/LibraryManagement.war /usr/local/tomcat/webapps/LibraryManagement.war

EXPOSE 8080
