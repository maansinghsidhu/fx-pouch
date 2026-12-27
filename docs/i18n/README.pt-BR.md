# FXPouch — Carteira de Viagem Multimoeda e Livro-Razão com Envelopes de Espécie e Cartão

**FXPouch** (`com.northfield.fxpouch`) é um aplicativo offline de orçamento de viagens e livro de câmbio desenvolvido com Kotlin e Jetpack Compose. Ele separa envelopes de dinheiro físico de cartões, amortiza taxas fixas e percentuais de caixas eletrônicos (ATM) na sua taxa de câmbio real, e expõe taxas ocultas de Conversión Dinámica de Moeda (DCC) em terminais e aeroportos.

## Recursos Principales

### Grátis para Sempre (100% Offline, Sem Anúncios, Sem Login Obrigatório)
- **Viagens e Envelopes Multimoeda Ilimitados:** Monitore envelopes de dinheiro físico junto a cartões em mais de 20 moedas.
- **Amortización de Taxas ATM:** Incorpore taxas fixas de caixas eletrônicos e porcentagens bancárias diretamente na taxa efetiva do seu envelope.
- **Seletor DCC ao Vivo:** Compare a oferta de um terminal na sua moeda com a taxa interbancária para identificar margens ocultas antes de tocar em **Pagar em Moeda Local**.
- **Autonomia Diária no Fuso Horário:** Calcule orçamentos locais diários e dias restantes no fuso horário do seu destino.
- **Superpoderes Nativos Android:** Widget de tela inicial para orçamento diário + Atalho de Configurações Rápidas (**Registro FX**) + Atalhos.
- **Portabilidade CSV e JSON:** Exporte planilhas CSV seguras e backups JSON quando quiser.

### FXPouch Pro (Atualização Opcional)
- **OCR Multilíngue com Gemini 2.5 Flash:** Escaneie recibos em papel e comprovantes ATM via CameraX extraindo moeda, estabelecimento, impostos/gorjeta e taxas.
- **Sincronización em Nuvem Cifrada:** Login opcional com Google e backup no Cloud Firestore.
- **Relatórios de Auditoria e Reembolso em PDF:** Gere relatórios em PDF multipágina para despesas corporativas ou reembolso.

## Garantía de Privacidad

| Garantia | Detalhes |
| :--- | :--- |
| Núcleo 100% Offline | Funciona em voos e sem roaming de dados |
| Sem Anúncios nem Rastreadores | Zero redes publicitárias ou rastreamento de comportamento |
| Sincronização em Nuvem Opcional | O login é estritamente opcional; os dados permanecem locais por padrão |
| Segurança de Fórmulas CSV | Protege as células contra injeções em células iniciadas por `=`, `+`, `-`, `@` |

## Compilar a partir do Código Fonte

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Licenciado sob a [Licença Apache 2.0](LICENSE).
