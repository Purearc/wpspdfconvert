# pdfconvert

## 打包命令

生成可部署到 Tomcat 的 `war`：

```bash
mvn clean package -DskipTests
```

生成可直接启动部署的可执行 `jar`：

```bash
mvn clean package -Pboot-jar -DskipTests
```

## 产物位置

- `war` 产物：`target/pdfconvert-0.0.1-SNAPSHOT.war`
- `jar` 产物：`target/pdfconvert-0.0.1-SNAPSHOT-exec.jar`
