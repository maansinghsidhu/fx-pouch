# Política de Privacidade — FXPouch

**Última atualização:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Endereço registrado:** 89 Queens Head Road, Birmingham, Reino Unido  
**ID do Pacote:** `com.northfield.fxpouch`

## 1. Armazenamento Local Offline
O FXPouch foi projetado para operar completamente offline. Todas as viagens, envelopes de moeda, taxas de câmbio personalizadas, cálculos de caixas eletrônicos e livros de despesas são armazenados localmente no seu dispositivo em um banco de dados Room criptografado em repouso e preferências DataStore.

## 2. Permissões Utilizadas
- **Câmera (`android.permission.CAMERA`):** Utilizada estritamente quando você abre o leitor Pro opcional de recibos para fotografar tickets de papel ou comprovantes ATM. As imagens são processadas sob demanda e não são enviadas a menos que você acione a extração por IA Gemini.
- **Internet (`android.permission.INTERNET`):** Utilizada estritamente para verificação opcional do Google Play Billing, extração opcional com Gemini 2.5 Flash e login opcional com Google / Cloud Firestore.

## 3. Conta Opcional e Sincronização em Nuvem
Você não precisa de uma conta para usar o FXPouch. Se optar por fazer login com o Google em **Configurações e Cofre na Nuvem**, o FXPouch usa o Google Credential Manager e o Firebase Authentication (locatário isolado `fx-pouch-gikgq`) para autenticar sua conta e armazenar seu backup em `/users/{uid}` no Cloud Firestore (`fx-pouch`). Nenhum outro usuário pode ler ou gravar seus registros.

## 4. Extração de Recibos por IA
Quando você toca explicitamente em **Capturar e Escanear Recibo** ou **Extrair Campos Estruturados** como usuário Pro, a imagem ou texto do recibo é enviado para o Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para extrair o estabelecimento, moeda, total, impostos/gorjeta e taxas de caixa. O FXPouch não usa seus recibos para anúncios direcionados.

## 5. Exportação, Retenção e Exclusão de Dados
Você pode exportar seus dados como CSV, JSON ou PDF a qualquer momento, excluir viagens ou despesas individualmente de forma local, ou sair da conta e solicitar a exclusão do backup em nuvem entrando em contato com `maanindersinghsidhu@gmail.com`.

## 6. Contato
Para dúvidas de privacidade ou solicitações de exclusão de dados, entre em contato com **Northfield Software LTD** em `maanindersinghsidhu@gmail.com`.
