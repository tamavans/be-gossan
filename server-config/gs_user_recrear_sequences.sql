/* Formatted on 05/11/2024 13:02:37 (QP5 v5.318) */
CREATE SEQUENCE DOMAINS_SEQ_ID START WITH 10000
                               MAXVALUE 9999999999
                               MINVALUE 10000
                               NOCYCLE
                               NOCACHE
                               NOORDER;

CREATE SEQUENCE GROUPS_SEQ_ID START WITH 10000
                              MAXVALUE 9999999999
                              MINVALUE 10000
                              NOCYCLE
                              NOCACHE
                              NOORDER;

CREATE SEQUENCE GSUSER_SEQ_DOMAIN START WITH 10000
                                  MAXVALUE 9999999999
                                  MINVALUE 10000
                                  NOCYCLE
                                  NOCACHE
                                  NOORDER;

CREATE SEQUENCE GSUSER_SEQ_GROUP START WITH 10000
                                 MAXVALUE 9999999999
                                 MINVALUE 10000
                                 NOCYCLE
                                 NOCACHE
                                 NOORDER;

CREATE SEQUENCE GSUSER_SEQ_GROUP_MEMBERS START WITH 10000
                                         MAXVALUE 9999999999
                                         MINVALUE 10000
                                         NOCYCLE
                                         NOCACHE
                                         NOORDER;