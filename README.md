<p align="center"><a href="https://dataease.io"><img src="https://dataease.oss-cn-hangzhou.aliyuncs.com/img/dataease-logo.png" alt="DataEase" width="300" /></a></p>
<h3 align="center">人人可用的开源数据可视化分析工具</h3>
<p align="center">
  <a href="https://www.gnu.org/licenses/gpl-3.0.html"><img src="https://img.shields.io/github/license/dataease/dataease?color=%231890FF" alt="License: GPL v3"></a>
  <a href="https://app.codacy.com/gh/dataease/dataease?utm_source=github.com&utm_medium=referral&utm_content=dataease/dataease&utm_campaign=Badge_Grade_Dashboard"><img src="https://app.codacy.com/project/badge/Grade/da67574fd82b473992781d1386b937ef" alt="Codacy"></a>
  <a href="https://github.com/dataease/dataease/releases/latest"><img src="https://img.shields.io/github/v/release/dataease/dataease" alt="Latest release"></a>
  <a href="https://github.com/dataease/dataease"><img src="https://img.shields.io/github/stars/dataease/dataease?color=%231890FF&style=flat-square" alt="Stars"></a>
  <a href="https://app.fossa.com/projects/git%2Bgithub.com%2F1dataease%2Fdataease?ref=badge_shield"><img src="https://app.fossa.com/api/projects/git%2Bgithub.com%2Fdataease%2Fdataease.svg?type=shield" alt="FOSSA Status"></a>  
</p>

<hr/>

## Fork 说明

本仓库是基于 [DataEase 官方仓库](https://github.com/dataease/dataease.git) 的 fork 版本，当前代码基线按 DataEase `1.18.18` 维护，并在此基础上进行 OceanBase Oracle 模式数据源适配。

本 fork 保留原项目的版权声明、开源协议与许可证文件。DataEase 原项目版权归 [FIT2CLOUD 飞致云](https://fit2cloud.com/) 及其贡献者所有；本仓库中的修改内容同样遵循原项目的 GNU General Public License version 3 (GPLv3) 协议发布。使用、分发或二次修改本仓库代码时，请继续遵守 [LICENSE](./LICENSE) 中的 GPLv3 条款。

**本 fork 的主要变更：**

-   新增 OceanBase Oracle 模式数据源类型 `obOracle`；
-   引入 OceanBase Connector/J 驱动 `oceanbase-client-2.4.17.jar`；
-   支持 OceanBase Oracle 租户的数据源连接、Schema 获取和连通性校验；
-   支持直连 OBServer 与通过 OBProxy/ODP 访问的用户名格式：
    -   直连 OBServer：`username@tenant`，常见端口 `2881`；
    -   OBProxy/ODP：`username@tenant#cluster`，常见端口 `2883`。
-   数据源创建页增加 OceanBase Oracle 图标与配置入口。

## OceanBase Oracle 适配说明

本 fork 适配的是 OceanBase 数据库 Oracle 模式租户，连接信息与 DataEase 其他 JDBC 数据源保持一致：

-   Driver：`com.oceanbase.jdbc.Driver`；
-   URL：由页面配置自动生成，格式为 `jdbc:oceanbase://HOST:PORT/DATABASE`；
-   Host：OceanBase OBServer 或 OBProxy/ODP 地址；
-   Port：直连 OBServer 常见端口为 `2881`，OBProxy/ODP 常见端口为 `2883`，以实际环境为准；
-   Database / Schema：可填写目标 Schema；如留空，默认按用户名中的账号部分转为大写作为 Schema，例如 `test@obora#obdemo` 默认 Schema 为 `TEST`；
-   Username：支持 `username@tenant` 和 `username@tenant#cluster`；
-   Password：租户用户密码。

当前内置驱动为 OceanBase Connector/J `2.4.17`。DataEase 内部版本校验按 JDBC metadata 返回的 major version `1,2,3,4,5` 放行；本地 OceanBase `4.2.5.7` 在 Oracle 租户下通过该驱动返回 major version `5`。官方兼容范围以 OceanBase Connector/J 文档为准，常见覆盖 OceanBase Database `V1.4.x`、`V2.0.x`、`V2.1.x`、`V2.2.x`、`V3.1.x`、`V3.2.x`、`V4.x.x`，Java 环境要求为 Java 8 及以上。

### 打包说明

DataEase `1.18.18` 使用的部分 Pentaho/Kettle 老依赖在公开 Maven 源中缺少完整 POM，直接用源码打出的 jar 可能缺少运行期依赖。为保证换机器后仍能稳定生成可运行镜像，本 fork 提供 `scripts/repack-official-jar.sh`：先正常编译本地代码，再以官方 `registry.cn-qingdao.aliyuncs.com/dataease/dataease:v1.18.18` 镜像中的 jar 作为依赖基线，覆盖本 fork 编译出的业务类和插件 jar。

推荐流程：

```sh
# 1. 使用 JDK 11 生成 backend jar
mvn -pl core/backend -am -DskipTests -Dmaven.test.skip=true -Dmaven.antrun.skip=true package

# 2. 用官方 1.18.18 jar 补齐运行期依赖并覆盖本地改动
scripts/repack-official-jar.sh 1.18.18

# 3. 构建镜像
docker build --build-arg IMAGE_TAG=1.18.18 -t dataease-ob-oracle:1.18.18 .
```

Docker 容器中访问宿主机 OceanBase 时，Host 请使用 `host.docker.internal`；若直接在宿主机 Java 进程中运行 DataEase，则可使用 `127.0.0.1`。

## 什么是 DataEase？

DataEase 是开源的数据可视化分析工具，帮助用户快速分析数据并洞察业务趋势，从而实现业务的改进与优化。DataEase 支持丰富的数据源连接，能够通过拖拉拽方式快速制作图表，并可以方便的与他人分享。

![de-architecture](https://dataease.io/images/screenshot/de-chart-new.jpg)

**DataEase 的功能包括：**

-   图表展示：支持 PC 端、移动端、大屏;
-   图表制作：支持丰富的图表类型(Apache ECharts / AntV)、支持拖拉拽方式快速制作仪表板;
-   数据引擎：支持直连模式、本地模式(基于 Apache Doris / Kettle 实现);
-   数据连接：支持数据仓库/数据湖、OLAP 数据库、OLTP 数据库、Excel 数据文件、API 等各种数据源。

## DataEase 的优势

-   开源开放：零门槛，线上快速获取和安装；快速获取用户反馈、按月发布新版本；
-   简单易用：极易上手，通过鼠标点击和拖拽即可完成分析；
-   秒级响应：集成 Apache Doris，超大数据量下秒级查询返回延时；
-   安全分享：支持多种数据分享方式，确保数据安全。

## DataEase 支持的数据源

<p align="center">
  <img src="https://dataease.io/images/dataSource/excel.jpg" alt="excel" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/mysql.png" alt="mysql" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/oracle.jpg" alt="oracle" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/sqlservel.jpg" alt="sqlserver" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/mariadb.jpg" alt="mariadb" border="0" width="155" height="107"/>  
  <img src="https://dataease.io/images/dataSource/elasticsearch.jpg" alt="elasticsearch" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/clickhouse.jpg" alt="clickhouse" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/doris.jpg" alt="doris" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/mongodb.jpg" alt="mongodb" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/redshift.jpg" alt="redshift" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/hive.png" alt="hive" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/DB2.jpg" alt="DB2" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/API.jpg" alt="API" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/TiDB.jpg" alt="TiDB" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/StarRocks.jpg" alt="StarRocks" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/PrestoDB.jpg" alt="PrestoDB" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/dm.jpg" alt="dm" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/kingbase.jpg" alt="KingBase" border="0" width="155" height="107"/>
  <img src="https://dataease.io/images/dataSource/kylin.jpg" alt="Kylin" border="0" width="180" height="107"/>
</p>

## DataEase 模板市场

-   [模板市场](https://dataease.io/templates/)

![模板市场](https://dataease.io/images/templates/templates.gif)

## 快速开始

**在线体验**

-   环境地址：<https://dataease.fit2cloud.com/>
-   用户名：demo
-   密码：dataease

**一键安装**

仅需两步快速安装 DataEase：

1. 准备一台不小于 8 G内存的 64位 Linux 主机；
2. 以 root 用户执行如下命令一键安装 DataEase。

```sh
curl -sSL https://dataease.oss-cn-hangzhou.aliyuncs.com/quick_start.sh | bash
```

**学习资料**

-   [在线文档](https://dataease.io/docs/v1)
-   [社区论坛](https://bbs.fit2cloud.com/c/de/6)

## DataEase v1 的技术栈

-   前端：[Vue.js](https://vuejs.org/)、[Element](https://element.eleme.cn/)
-   图库：[Apache ECharts](https://github.com/apache/echarts)、[AntV](https://antv.vision/zh)
-   后端：[Spring Boot](https://spring.io/projects/spring-boot)
-   中间件：[MySQL](https://www.mysql.com/)
-   数据处理：[Kettle](https://github.com/pentaho/pentaho-kettle)、[Apache Doris](https://github.com/apache/doris/)
-   基础设施：[Docker](https://www.docker.com/)

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=dataease/dataease&type=Date)](https://star-history.com/#dataease/dataease&Date)

## FOSSA Status

[![FOSSA Status](https://app.fossa.com/api/projects/git%2Bgithub.com%2Fdataease%2Fdataease.svg?type=large)](https://app.fossa.com/projects/git%2Bgithub.com%2Fdataease%2Fdataease?ref=badge_large)

## License

Copyright (c) 2014-2024 [FIT2CLOUD 飞致云](https://fit2cloud.com/), All rights reserved.

Licensed under The GNU General Public License version 3 (GPLv3)  (the "License"); you may not use this file except in compliance with the License. You may obtain a copy of the License at

<https://www.gnu.org/licenses/gpl-3.0.html>

Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the specific language governing permissions and limitations under the License.
