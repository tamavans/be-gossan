-- Querys para comprobar el estado de la bbdd

-- Clientes


-- Abonados
-- 
select count(1)
from cc_abonado_servicio abs
where abs.cod_sec = ( select max (sub.cod_sec) from cc_abonado_servicio sub where sub.cod_servicio = abs.cod_servicio and sub.cod_abonado = abs.cod_abonado)
      and abs.fec_baja is null
      and abs.cod_abonado IN (
                            select ab.cod_abonado 
                            from cc_abonados ab 
                            where ab.cod_sec = (select MAX(subab.cod_sec) from cc_abonados subab where subab.cod_abonado = ab.cod_abonado )
                                  and ab.fec_baja is not null )
                                  ---;
      order by cod_abonado, cod_servicio, cod_sec;
      
-- comprueba abonados que estan en cc y no est�n en bi  y deber�an estar.
select distinct (cod_abonado)
from cc_abonados c
where c.fec_instalacion is not null
  and (c.COD_PAQUETE is not null or c.COD_PLANTARIFARIO is not null)
  and not exists (select b.cod_abonado from bi_abonados b where b.cod_abonado = c.cod_abonado)
  and c.fec_hasta >= c.fec_instalacion   
 ;

-- compureba que no existan art�culos sin referencias en bbdd, resultado esperado 0
select count (1) from cc_abonado_articulo where TRIM( REF_ARTICULO ) is null or REF_ARTICULO  is null;

-- Comrpueba codsec distintos entre cc y bi, resultado esperado 0
select count(*)
from cc_abonado_servicio c
where c.cod_sec = (select MAX(subc.cod_sec) from cc_abonado_servicio subc where subc.cod_abonado = c.cod_abonado and subc.cod_servicio = c.cod_servicio)
and c.cod_sec <
(
  select cod_sec
  from bi_abonadoservicio b
  where b.cod_sec = (select MAX(subb.cod_sec) from bi_abonadoservicio subb where subb.cod_abonado = b.cod_abonado and subb.cod_servicio = b.cod_servicio)
  and c.cod_abonado = b.cod_abonado and c.cod_servicio = b.cod_servicio
)
;

-- Direcciones
-- clientes con tipos de dirección repetidos.
SELECT count(1), cod_cliente, A.COD_TIPO_DIRECCION
  FROM CC_DIRECCION A,
    CC_DIRECCION_CLIENTE B
  WHERE A.COD_DIRECCION   =B.COD_DIRECCION
  group by B.COD_CLIENTE, A.COD_TIPO_DIRECCION
  having count(1) >1
  ;
  
  -- reparar
  -- delete
  from CC_DIRECCION_CLIENTE cd
  where cod_cliente IN (SELECT cod_cliente
                          FROM CC_DIRECCION A,
                            CC_DIRECCION_CLIENTE B
                          WHERE A.COD_DIRECCION   =B.COD_DIRECCION 
                          group by B.COD_CLIENTE, A.COD_TIPO_DIRECCION
                          having count(1) >1) 
       and cod_direccion > (select min (s.cod_direccion) from cc_direccion_cliente s where s.cod_cliente = cd.cod_cliente)
       and exists (Select d.cod_direccion from cc_direccion d where d.cod_direccion = cd.cod_direccion and d.COD_TIPO_DIRECCION = 4) 

-- cod_sec repetidos en abonado_servicio
select cod_abonado, cod_servicio, cod_sec, count(cod_sec)
from bi_abonadoservicio
group by (cod_abonado, cod_servicio,cod_sec)
having count(cod_sec) >1

-- datos del stock: toda entrada debe tener su almacen y su codseq
select count(1)
from cc_iv_stocks_atributos
where COD_ALMACEN is  null and cod_seq is null;


-- comprueba que los servicios opc entre cc y bi sean iguales
SELECT *
FROM  CC_ABONADO_SERVICIO CS
WHERE CS.COD_SEC = (SELECT MAX (CSS.COD_SEC) FROM CC_ABONADO_SERVICIO CSS WHERE  CS.COD_ABONADO = CSS.COD_ABONADO AND CS.COD_SERVICIO = CSS.COD_SERVICIO)
    and exists ( select cod_abonado
                  FROM BI_ABONADOSERVICIO BS
                  WHERE BS.COD_SERVICIO = CS.COD_SERVICIO
                        AND BS.COD_ABONADO = CS.COD_ABONADO
                        AND BS.COD_SEC = (SELECT MAX(COD_SEC) FROM BI_ABONADOSERVICIO BSS WHERE BS.COD_ABONADO = BSS.COD_ABONADO AND BS.COD_SERVICIO = BSS.COD_SERVICIO)
                        AND BS.FEC_DESDE <> CS.FEC_DESDE
                        AND BS.FEC_HASTA <> CS.FEC_HASTA
                        AND BS.IMP_SERVICIO <> CS.IMP_PRECIO
                        ); 
						

UPDATE BI_ABONADOSERVICIO BS
SET
         bs.fec_desde= ( SELECT fec_desde
                  FROM  CC_ABONADO_SERVICIO CS
                  WHERE CS.COD_SEC = (SELECT MAX (CSS.COD_SEC) FROM CC_ABONADO_SERVICIO CSS WHERE  CS.COD_ABONADO = CSS.COD_ABONADO AND CS.COD_SERVICIO = CSS.COD_SERVICIO)
                        AND BS.COD_SERVICIO = CS.COD_SERVICIO
                        AND BS.COD_ABONADO = CS.COD_ABONADO),
         bs.fec_hasta=  ( SELECT fec_hasta
                  FROM  CC_ABONADO_SERVICIO CS
                  WHERE CS.COD_SEC = (SELECT MAX (CSS.COD_SEC) FROM CC_ABONADO_SERVICIO CSS WHERE  CS.COD_ABONADO = CSS.COD_ABONADO AND CS.COD_SERVICIO = CSS.COD_SERVICIO)
                        AND BS.COD_SERVICIO = CS.COD_SERVICIO
                        AND BS.COD_ABONADO = CS.COD_ABONADO),
         bs.IMP_SERVICIO= ( SELECT imp_precio
                  FROM  CC_ABONADO_SERVICIO CS
                  WHERE CS.COD_SEC = (SELECT MAX (CSS.COD_SEC) FROM CC_ABONADO_SERVICIO CSS WHERE  CS.COD_ABONADO = CSS.COD_ABONADO AND CS.COD_SERVICIO = CSS.COD_SERVICIO)
                        AND BS.COD_SERVICIO = CS.COD_SERVICIO
                        AND BS.COD_ABONADO = CS.COD_ABONADO)

                  WHERE  BS.COD_SEC = (SELECT MAX(COD_SEC) FROM BI_ABONADOSERVICIO BSS WHERE BS.COD_ABONADO = BSS.COD_ABONADO AND BS.COD_SERVICIO = BSS.COD_SERVICIO)

    AND EXISTS (
                      SELECT cod_abonado
                  FROM  CC_ABONADO_SERVICIO CS
                  WHERE CS.COD_SEC = (SELECT MAX (CSS.COD_SEC) FROM CC_ABONADO_SERVICIO CSS WHERE  CS.COD_ABONADO = CSS.COD_ABONADO AND CS.COD_SERVICIO = CSS.COD_SERVICIO)
                        AND BS.COD_SERVICIO = CS.COD_SERVICIO
                        AND BS.COD_ABONADO = CS.COD_ABONADO
                        AND BS.FEC_DESDE <> CS.FEC_DESDE
                        AND BS.FEC_HASTA <> CS.FEC_HASTA
                        AND BS.IMP_SERVICIO <> CS.IMP_PRECIO
                        ); 

						
--- servicios opcionales q no estan asociados al paquete actual y no tienen fecha hasta

SELECT * 
FROM CC_ABONADO_SERVICIO BS
WHERE 
      BS.COD_SERVICIO <> -999
      AND BS.FEC_HASTA IS NULL
      AND NOT EXISTS (SELECT COD_SERVICIO 
                    FROM  MK_PAQUETE_SERVICIO MK
                    WHERE MK.COD_SERVICIO = BS.COD_SERVICIO
                      AND MK.COD_PAQUETE = (SELECT COD_PAQUETE
                                             FROM CC_ABONADOS A
                                             WHERE A.COD_SEC = (SELECT MAX (COD_SEC) FROM CC_ABONADOS B WHERE B.COD_ABONADO = A.COD_ABONADO)
                                              AND A.COD_ABONADO = BS.COD_ABONADO)
                    )
;

-- comprueba q no existan servicio opcionales con historico y sin fec_hasta
SELECT count(*) as total
FROM CC_ABONADO_SERVICIO S
WHERE S.COD_SEC < (SELECT MAX(COD_SEC) FROM CC_ABONADO_SERVICIO V WHERE V.COD_SERVICIO = S.COD_SERVICIO AND V.COD_ABONADO = S.COD_ABONADO)
      and fec_hasta is null
;

-- comprueba q no existan m�s de un impuesto por conceptos
SELECT COUNT(1),COD_CONCEPTO, COD_GRPSERVICIO
FROM BI_GRPSERVICIO_CONCEPTO
WHERE FEC_HASTA is null
GROUP BY (COD_CONCEPTO, COD_GRPSERVICIO)
having count(1)>1;

-- comprueba q no existan en cartera movimiento con el tipoDocum a null
SELECT count(1), 'CARTERA' as TIPO
FROM CO_CARTERA
WHERE TIP_DOCUM IS NULL
UNION 
SELECT COUNT(1), 'INTRO' as TIPO
FROM CO_INTRO_CARTERA
WHERE TIP_DOCUM IS NULL
UNION 
SELECT COUNT(1), 'CANCELADO' as TIPO
FROM CO_cancelado
WHERE TIP_DOCUM is null;

-- correcciones para movimientos sin tip docum.
update co_cancelado A 
	set tip_docum=(select tip_docum from bi_factura where num_factinterno=A.num_factinterno)
    where tip_docum is null;
update co_cartera A 
	set tip_docum=(select tip_docum from bi_factura where num_factinterno=A.num_factinterno)
    where tip_docum is null;
update co_intro_cartera A 
	set tip_docum=(select tip_docum from bi_factura where num_factinterno=A.num_factinterno)
    where tip_docum is null;
	
-- controlar el estado de abonados_desc_tarif para no tener problemas con el tasador.
SELECT VALUE FROM GS_PARAM WHERE ID LIKE 'DESC_TARIF_COMPATIBLE';
SELECT cod_descullam
FROM CC_ABONADOS_DESC_TARIF C
WHERE C.COD_SEC = (SELECT MAX (D.COD_SEC) FROM CC_ABONADOS_DESC_TARIF D WHERE D.COD_ABONADO = C.COD_ABONADO)
    and c.cod_descullam <> ( SELECT COD_PATRONTASABLE_DESCUENTO
                            FROM BI_ABONADOS B
                            WHERE B.COD_SEC = (SELECT MAX (U.COD_SEC) FROM BI_ABONADOS U WHERE U.COD_ABONADO = B.COD_ABONADO)
                              AND B.COD_ABONADO = C.COD_ABONADO)

  ;
  delete CC_ABONADOS_DESC_TARIF where (select VALUE from GS_PARAM where ID='DESC_TARIF_COMPATIBLE' )=1;
  
  --
-- Revisamos que el formato sea: lenguaje_country, por ejemplo es_ES, ca_ES
--
SELECT *
  FROM GS_PARAM
 WHERE ID = 'LOCALE_FECHA_EFMAIL';
 
 
 
 ---
 --- Caso que tengamos clientes con mas de un mandato asociado sin tener dos o mas numeros de cuenta, 
 --- mostrarmos los registros cuyo num de cuenta no est� en bi, por tanto estan mal.
 ---
select  count (1) 
from CO_REFERENCIAS_REMESA r
where r.TXT_CTA_ACT   not in  (
  select b.txt_numformatopago
  from bi_clientes b
  where b.cod_periodo = :codperiodo --10116
    and b.cod_cliente = r.cod_cliente
  )
  and r.cod_cliente in (
      select distinct cod_cliente
      from CO_REFERENCIAS_REMESA 
      where cod_cliente not in (select distinct cod_cliente
                                from CC_CLIENTE_FACTURAS
                                )
      group by cod_cliente
      having count(1)>1
    );

	
-- 
-- Identificar potenciales problemas de abonados en baja, con discrepancia en los opcionales.
--
select *
from CC_ABONADO_SERVICIO abserv
where cod_abonado in ( select c.cod_abonado 
                        from cc_abonados c
                        where c.cod_sec = (select MAX(s.cod_sec)
                                            from cc_abonados s
                                            where s.cod_abonado = c.cod_abonado)
                              and c.fec_baja is not null
                              and c.fec_instalacion is not null
                                            )
      and abserv.cod_sec = (select MAX(sa.cod_sec)
                            from CC_ABONADO_SERVICIO sa
                            where sa.cod_servicio = abserv.cod_servicio
                            and sa.cod_abonado = abserv.cod_abonado)
      and abserv.cod_servicio <> -999
      
      and not exists (select bi.cod_servicio
                    from bi_abonadoservicio bi
                     where abserv.cod_abonado = bi.cod_abonado
                      and abserv.cod_servicio = bi.cod_servicio
                      and abserv.cod_sec = (
                        select MAX(sbi.cod_sec)
                        from bi_abonadoservicio sbi
                        where sbi.cod_abonado = bi.cod_abonado
                          and sbi.cod_servicio= bi.cod_servicio
                      )
                      and to_char(abserv.fec_hasta,'DD/MM/YYYY') = to_char(bi.fec_hasta,'DD/MM/YYYY')
                      -- and to_char(abserv.fec_desde,'DD/MM/YYYY') = to_char(bi.fec_desde,'DD/MM/YYYY')
                    )
      and (select count(1)
                    from bi_abonadoservicio bi
                     where abserv.cod_abonado = bi.cod_abonado
                      and abserv.cod_servicio = bi.cod_servicio)>0
  order by cod_abonado, cod_servicio, cod_sec

  
  --
  --- identifica servicios opcionales con diferentes versiones entre bi y cc
  ---
  
  
select count(1), cod_abonado, cod_servicio
from CC_ABONADO_SERVICIO a
where cod_servicio <> -999
    and cod_abonado in ( select c.cod_abonado 
                          from cc_abonados c
                          where c.cod_sec = (select MAX(s.cod_sec)
                                              from cc_abonados s
                                              where s.cod_abonado = c.cod_abonado)
                                and c.fec_instalacion is not null
                                            )
group by a.cod_servicio, a.cod_abonado
having count (1) <> ( select count(1)
                      from BI_ABONADOSERVICIO b
                      where b.cod_servicio = a.cod_servicio
                          and b.cod_abonado = a.cod_abonado
                          group by b.cod_abonado, b.cod_servicio
                          )
						  ;

-- servicios sin algunos de sus conceptos
select count(1) 
from (
        select COD_CONCEPTO_CARGO as cod_concepto from mk_servicios
        union 
        select COD_CONCEPTO_DESCUENTO as cod_concepto from mk_servicios
        union 
        select COD_CONCEPTO_DEV_DESCUENTO as cod_concepto from mk_servicios
        union 
        select COD_CONCEPTO_DEVOLUCION as cod_concepto from mk_servicios
) 
where cod_concepto not in (select cod_concepto from bi_conceptos);
						  
-- clientes no borrados del todo
select count(1) from CC_CLIENTE_ATRIBUTO
where cod_cliente not in (select distinct cod_cliente from cc_clientes);

delete CC_CLIENTE_ATRIBUTO
where cod_cliente not in (select distinct cod_cliente from cc_clientes);

-- comprobar el estado de contrato y tercero en sage, no debe devolver registros.
select distinct cod_cliente from cc_cliente_atributo c where 
(0 = (select count(1) from cc_cliente_atributo where cod_cliente = c.cod_cliente and cod_atributo = 8000006 and txt_valor is not null)
and 
1 = (select count(1) from cc_cliente_atributo where cod_cliente = c.cod_cliente and cod_atributo = 8000007 and txt_valor is not null)
)
or 
(1 = (select count(1) from cc_cliente_atributo where cod_cliente = c.cod_cliente and cod_atributo = 8000006 and txt_valor is not null)
and 
0 = (select count(1) from cc_cliente_atributo where cod_cliente = c.cod_cliente and cod_atributo = 8000007 and txt_valor is not null)
);

-- Esta consulta nos indica que hay servicio en bi que no estan en cc y entiendo que hay que borrarlos.

select cod_abonado, cod_servicio, fec_desde as BI_FEC_DESDE , fec_hasta as BI_FEC_HASTA
from BI_ABONADOSERVICIO b
where not exists (select c.cod_abonado from cc_abonado_servicio c
                                where c.cod_abonado = b.cod_abonado
                                            and c.cod_servicio = b.cod_servicio     
                                    )

-- para eliminar los registros

-- delete BI_ABONADOSERVICIO b
-- where not exists (select c.cod_abonado from cc_abonado_servicio c
--                                 where c.cod_abonado = b.cod_abonado
--                                             and c.cod_servicio = b.cod_servicio     );

-- esta consulta identifica los casos de cc y bi abonado servicios que no estan bien configurados: no estan en cc o tienen una fecha distinta, creo que sería interesante comparar tb el importe

select cod_abonado, cod_servicio, fec_desde as BI_FEC_DESDE , fec_hasta as BI_FEC_HASTA
from BI_ABONADOSERVICIO b
where not exists (select c.cod_abonado from cc_abonado_servicio c
                                where c.cod_abonado = b.cod_abonado
                                            and c.cod_servicio = b.cod_servicio
                                                and (TRUNC (C.FEC_DESDE)=TRUNC (b.fec_desde)  or TRUNC (C.FEC_DESDE) <  (select TRUNC (ab.fec_instalacion)
                                                                                                                from cc_abonados ab where ab.cod_abonado = b.cod_abonado
                                                                                                                and ab.fec_instalacion is not null and rownum <2) )
                                                and ((c.fec_hasta is null and b.fec_hasta is null) or  TRUNC (c.FEC_HASTA) = TRUNC (b.FEC_HASTA))
            
            ;

-- es la misma query pero nos saca lo que hay en cc y bi para comparar


select 'cc', cod_abonado, cod_servicio, cod_sec, fec_desde, fec_hasta, null as FINSTALL from CC_ABONADO_SERVICIO ccabs where exists (
		select b.cod_abonado
		from BI_ABONADOSERVICIO b
		where not exists (select c.cod_abonado from cc_abonado_servicio c
										where c.cod_abonado = b.cod_abonado
													and c.cod_servicio = b.cod_servicio
														and (TRUNC (C.FEC_DESDE)=TRUNC (b.fec_desde)  or TRUNC (C.FEC_DESDE) <  (select TRUNC (ab.fec_instalacion)
																														from cc_abonados ab where ab.cod_abonado = b.cod_abonado
																														and ab.fec_instalacion is not null and rownum <2) )
														and ((c.fec_hasta is null and b.fec_hasta is null) or  TRUNC (c.FEC_HASTA) = TRUNC (b.FEC_HASTA))
													   
											)
						and b.cod_abonado = ccabs.cod_abonado
						and b.cod_servicio = ccabs.cod_servicio  
						 and b.cod_sec = ccabs.cod_sec
		 
		)
		union
		select 'bi', cod_abonado,  cod_servicio, cod_sec, fec_desde, fec_hasta, (select TRUNC (ab.fec_instalacion)
																														from cc_abonados ab where ab.cod_abonado = biabs.cod_abonado
																														and ab.fec_instalacion is not null and rownum <2) as FINSTALL

		from BI_ABONADOSERVICIO biabs where exists (
		select b.cod_abonado
		from BI_ABONADOSERVICIO b
		where not exists (select c.cod_abonado from cc_abonado_servicio c
										where c.cod_abonado = b.cod_abonado
													and c.cod_servicio = b.cod_servicio
														and (TRUNC (C.FEC_DESDE)=TRUNC (b.fec_desde)  or TRUNC (C.FEC_DESDE) <  (select TRUNC (ab.fec_instalacion)
																														from cc_abonados ab where ab.cod_abonado = b.cod_abonado
																														and ab.fec_instalacion is not null and rownum <2) )
														and ((c.fec_hasta is null and b.fec_hasta is null) or  TRUNC (c.FEC_HASTA) = TRUNC (b.FEC_HASTA))
													   
											)
						and b.cod_abonado = biabs.cod_abonado
						and b.cod_servicio = biabs.cod_servicio           
						and b.cod_sec = biabs.cod_sec 
		 
	)
	order by cod_abonado, cod_sec, fec_desde
	;
