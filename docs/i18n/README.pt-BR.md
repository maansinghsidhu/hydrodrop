# HydroDrop — Perda por Atrito em Tubulações & Dimensionador DFU/WSFU

**HydroDrop** (`com.northfield.hydrodrop`) é uma bancada de trabalho hidráulica comercial para Android que funciona offline, construída para encanadores, engenheiros hidrônicos e orçamentistas MEP.

## Principais Recursos
- **Matriz de Peças IPC/UPC WSFU & DFU**: Conte peças de caixa e válvula de descarga com conversão de demanda da curva de Hunter ao vivo (`GPM`), dimensionamento de ramales frios/quentes/DWV e ajustes de elevação estática.
- **Tela de Telemetria de Colunas Hazen-Williams**: Esquema interativo de colunas multiramal com barras térmicas de velocidade FPS codificadas por cores (limites de `5 ft/s` quente, `8 ft/s` fria) e depurador de curva de perda de carga de diâmetro nominal tocável/arrastável em PEX-A, PEX-B, Cobre Tipo L/M e CPVC.
- **Orçamento & Share Target**: Aceite notas de peças CSV/texto diretamente via Android Share Sheet, exporte orçamentos CSV seguros para fórmulas e visualize consultas de WSFU para tubos ao vivo através do Widget de Tela Inicial Jetpack Glance.
- **Suíte Pro**: Play Billing v8 (`monthly`, `yearly`, `lifetime`), Firebase AI Logic (`gemini-2.5-flash`) extrator de esboços e folhas de especificação de encanamento, relatórios de cálculo PDF com marca prontos para inspetores, matriz completa de comparação de materiais, predefinições de `Cv` de válvulas personalizadas e backup opcional no Cloud Firestore multi-tenant.
