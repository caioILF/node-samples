# Widget Android – Hired Cases 2026

Widget 4x2 de tela inicial: total contratado, % da meta de US$ 1.000.000, nº de contratos,
ticket médio, mês corrente, cancelados e líquido. Baseado nos "Headline figures" do artefato.

## Arquitetura
Planilha → Apps Script (somente agregados, protegido por token) → Widget (cache local).
O widget nunca recebe nomes de clientes, POs ou linhas da planilha.

## Passos
1. **Apps Script**: em script.google.com, novo projeto, cole `apps-script/Code.gs`.
   Em Configurações do projeto > Propriedades do script, crie `WIDGET_TOKEN` com um valor longo e aleatório.
   Implantar > Nova implantação > App da Web (executar como "Eu", acesso "Qualquer pessoa").
   Autorize o acesso à planilha e copie a URL `/exec`.
   Teste no navegador: `<URL>?token=<TOKEN>` deve retornar JSON.
2. **Android**: copie `android/local.properties.example` para `android/local.properties` e preencha.
   Abra a pasta `android` no Android Studio, aguarde o sync (ele cria o Gradle wrapper) e rode no aparelho.
3. No Android: toque e segure na tela inicial > Widgets > "Hired Cases 2026".

## Comportamento
- Atualização automática a cada ~30 min (mínimo do Android); toque no valor total para atualizar na hora; toque no restante para abrir o dashboard.
- Se a atualização falhar, exibe o último valor em cache.

## Premissas a validar (não testado)
- Projeto escrito sem compilação (sem Android SDK no ambiente de geração); pode exigir ajuste de versões do Gradle/AGP.
- Contratos = linhas com PO preenchido nas abas JAN–DEC; valor = coluna "Total Case Value"; mês = nome da aba.
- Cancelados = linhas da aba CANCELEDS cujo PO consta nos contratos de 2026. Confira os totais contra o dashboard.
- O token vai embutido no APK (BuildConfig). Use apenas no seu aparelho e não distribua o APK.

## Samsung (One UI)
- Requer Gradle 8.9 ou superior (AGP 8.7.3); o Android Studio atual costuma sugerir a atualização do wrapper.
- Ajuste recomendado no aparelho: Configurações > Aplicativos > Hired Cases 2026 > Bateria > "Sem restrições", e desative "Colocar apps não usados em repouso", para o widget continuar atualizando.
- Se o Android Studio oferecer SDK/AGP mais recentes compatíveis com a sua versão do Android, pode atualizar `compileSdk` e `targetSdk`.
