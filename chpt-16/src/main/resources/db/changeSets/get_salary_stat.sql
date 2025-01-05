-- liquibase formatted sql
-- changeset maciej.parandyk:create-get_salary_stat-function
create or replace function "office"."get_salary_stat"(out "min_sal" INT, out max_sal INT, out avg_sal NUMERIC)
    language plpgsql
as $$
    BEGIN
        select min(e.salary), max(e.salary), avg(e.salary)::NUMERIC(7, 2)
        INTO "min_sal", "max_sal", "avg_sal"
        from "office"."employee" "e";
    END
$$;