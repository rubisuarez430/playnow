# Legacy database design

First version of the PlayNow database (Spanish table names), kept as a record of the design process:

* `playnow_mysql.mwb` – MySQL Workbench model.
* `playnow_mysql.sql` – MySQL script generated from the model.
* `playnow_postgres_v1_es.sql` – first PostgreSQL script.

The current schema lives in the migrations (`backend/src/main/resources/db/migration`); `../playnow.sql` is the complete script generated from them. Running it also drops the tables of this old version.
