flowchart TB
usuario["Colaborador, Gestor e Diretor"]

    subgraph sistema["Plataforma de Governança de IA"]
        frontend["Aplicação Web<br/>Interface e dashboards"]
        backend["API Spring Boot<br/>Monólito modular"]
        analytics["ETL e Analytics em Python<br/>Tratamento, KPIs, ROI e scores"]
        banco[("PostgreSQL<br/>Dados organizacionais, métricas e auditoria")]
    end

    csv["Arquivos CSV / Fontes corporativas"]
    ia["API do provedor de IA"]

    usuario -->|"HTTPS"| frontend
    frontend -->|"REST/JSON + JWT"| backend
    backend -->|"SQL"| banco
    backend -->|"Executa ou solicita análises"| analytics
    analytics -->|"Importa e trata dados"| csv
    analytics -->|"Persiste dados tratados e indicadores"| banco
    backend -->|"Prompt autorizado via HTTPS"| ia
    ia -->|"Resposta e metadados de consumo"| backend