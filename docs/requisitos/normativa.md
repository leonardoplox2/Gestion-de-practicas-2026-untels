# Reglas del reglamento y supuestos

Fuente: Reglamento de Prácticas Pre Profesionales para Estudiantes de la UNTELS, FIG (RCO N.° 001-2020-UNTELS) y Reglamento Académico (RCO N.° 201-2017-UNTELS).

## Reglas que el sistema debe validar

| Regla | Valor | Artículo |
|---|---|---|
| Alcance | Estudiantes del VII al X ciclo | Art. 5.5 |
| Requisito para pedir carta | 6.º ciclo aprobado o ≥ 141 créditos | Art. 18 b |
| Emisión de carta de presentación | Máximo 48 h desde recibida la documentación | Art. 18 |
| Requisitos de la entidad | Razón social, ubicación verificable, vacante | Art. 20 |
| Duración mínima | 3 meses (continuos o acumulados, tramos ≥ 1 mes) o 300 h | Art. 21 |
| Jornada máxima | 6 h/día o 30 h/semana | Art. 21 |
| Validar trabajo actual | VII ciclo aprobado; Director asigna supervisor | Art. 28 |
| Entrega de informe final | Dentro de 30 días tras terminar, con certificado de la entidad | Art. 29 |
| Evaluación de la Comisión | Máximo 7 días hábiles | Art. 29 |
| Ampliación | Una sola, +30 días, pedida antes del vencimiento y con sustento | Art. 30 |
| Vencimiento sin informe | Pérdida de validez de la práctica | Art. 30 |
| Constancia final | La emite el Director tras dictamen del Presidente de Comisión | Art. 10 |
| Casos no contemplados | Director → Coordinador de Facultad → Vicepresidente Académico | 2.ª DCF |

## Formatos

F-01 Carta de presentación · F-02 Convenio · F-03 Carta de compromiso · F-04 Ficha de registro · F-05 Certificado de la entidad · F-06 Informe final (Arial 11, interlineado 1,5, márgenes 2,54).

## Supuestos confirmados por el equipo

- **S1** La Comisión verifica los requisitos de la entidad (Art. 20).
- **S2** El estudiante puede subsanar una solicitud observada sin límite de intentos.
- **S3** F-03 y F-04 se usan entre la firma del convenio y el inicio.
- **S4** En la ruta normal la Comisión asigna al docente supervisor.
- **S5** Un informe observado se corrige y se vuelve a presentar.
- **S6** Los 30 días y las 48 h son calendario y corridas; solo los 7 días de la Comisión son hábiles.
- **S7** El certificado de la entidad (F-05) y la constancia de PPP del Director son documentos distintos.
- **S8** Cada ruta tiene su umbral (Art. 18 b, Art. 28, Art. 5.5).
- **S9** La ruta pública por concurso (SERVIR) también exige carta de presentación.

## Supuestos de diseño

- **A1** La entidad receptora tiene cuenta propia en el sistema.
- **A2** Ciclo y créditos se consultan al sistema académico; si no hay integración, el récord se sube y se valida a mano.
- **A3** Se registran horas para comprobar el Art. 21.
- **A4** Rol Administrador e inicio de sesión por rol (Avance 3).
- **A5** Un módulo de IA prepara una preevaluación del informe final. Revisa el informe con base en el reglamento, el banco de observaciones y la plantilla del informe de evaluación. La IA solo propone. El docente revisor confirma, modifica, agrega o elimina cada observación y tiene la última palabra. Ver [ADR 0002](../adr/0002-evaluacion-informe-con-ia.md).
- **A6** El Presidente de Comisión asigna al docente revisor. Puede ser el mismo docente supervisor de la práctica o un docente distinto.
- **A7** Al presentar el informe final, el estudiante adjunta una declaración jurada y el expediente se deriva solo al Presidente de Comisión.
- **A8** El informe de evaluación revisado sigue esta ruta: docente revisor → Presidente de Comisión → Secretaría → estudiante. El profesor no entregó un formato oficial, así que se usa la plantilla propia de [`plantilla-informe-evaluacion.md`](plantilla-informe-evaluacion.md).
- **A9** El proceso actual de revisión (papel, mesa de partes, revisión manual) está reconstruido de la explicación del profesor; ver [`../procesos/proceso-actual-propuesto.html`](../procesos/proceso-actual-propuesto.html). Conviene validarlo con él.
