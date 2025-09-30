# env.sample.sh
# このファイルはサンプルです。実際の接続情報は scripts/env.sh に記載し、絶対にGitへコミットしないでください。
# SF_URL, SF_USER, SF_PASSWORD などの値は適宜書き換えてご利用ください。

export SF_URL="jdbc:snowflake://<your_account>.snowflakecomputing.com/"
export SF_USER="<your_user>"
export SF_PASSWORD="<your_password>"
export SF_WAREHOUSE="<your_warehouse>"
export SF_DATABASE="<your_database>"
export SF_SCHEMA="<your_schema>"