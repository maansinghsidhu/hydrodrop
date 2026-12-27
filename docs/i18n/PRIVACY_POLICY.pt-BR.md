# Política de Privacidade — HydroDrop

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido  
**E-mail de Contato:** maanindersinghsidhu@gmail.com  
**Política Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydrodrop

## 1. Arquitetura Offline
O HydroDrop realiza todas as conversões de demanda IPC/UPC WSFU/DFU, cálculos de perda por atrito Hazen-Williams, exportações CSV/PDF e armazenamento em banco de dados local Room diretamente no seu dispositivo, sem login obrigatório e sem SDKs de anúncios de terceiros.

## 2. Sincronização em Nuvem Opcional & Recursos de IA (Pro)
- **Google Sign-In & Cloud Firestore:** Se você opcionalmente fizer login via Google Credential Manager, o HydroDrop armazenará seus projetos hidráulicos salvos em um banco de dados de locatário isolado (`hydrodrop`) escopado exclusivamente para o seu ID de usuário (`/users/{uid}/...`).
- **Extrator de Esboço & Especificação por IA:** Quando você escolhe analisar um esboço em bloco de notas ou nota de especificação com o Firebase AI Logic (`gemini-2.5-flash`), apenas a imagem/texto selecionada para essa solicitação é transmitida via TLS para gerar contagens de peças estruturadas.
- **Google Play Billing:** Assinaturas e compras vitalícias são processadas com segurança pelo Google Play. O HydroDrop não coleta ou armazena números de cartões de pagamento.

## 3. Permissões & Exclusão de Dados
O HydroDrop solicita zero permissões sensíveis em tempo de execução (como câmera, contatos ou localização) e usa o Seletor de Fotos do Android que preserva a privacidade para importações opcionais de esboços. Você pode excluir projetos locais dentro do aplicativo a qualquer momento ou solicitar a exclusão da conta na nuvem enviando um e-mail para `maanindersinghsidhu@gmail.com`.
