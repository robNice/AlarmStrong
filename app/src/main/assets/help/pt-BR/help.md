# Ajuda

O Alarmstrong (pronuncia-se “Al Armstrong”) controla seu sistema de alarme Alarmo no Home Assistant: ver o estado, armar, desarmar e receber avisos de um atraso de entrada ou de um alarme. O app se comunica diretamente com seu Home Assistant, sem nenhum outro servidor no meio.

[toc] Conteúdo

## Configuração

Você precisa de um Home Assistant com a integração Alarmo configurada. Todo o resto é feito nas configurações, que você abre com a engrenagem no canto superior direito. As alterações só valem depois que você toca em “Salvar”.

### Conexão com o Home Assistant

![Aba Conexão](settings_connection.webp)

- URL do Home Assistant: o endereço que você também abre no navegador, com http:// ou https:// e a porta, se necessário.
- Token de acesso de longa duração: crie-o no Home Assistant, no seu perfil, em “Segurança”. O Home Assistant o mostra apenas uma vez, então copie-o na hora.
- “Testar conexão” verifica os dois e informa quantos painéis do Alarmo foram encontrados.
- O (i) ao lado dos campos os explica em detalhes.

### Painéis e tema

![Aba Aparência](settings_display.webp)

- Na aba “Aparência” você escolhe um tema claro ou escuro, ou segue o do sistema.
- Abaixo ficam os painéis do Alarmo. Um painel é uma única área ou o painel mestre, que reúne todas as áreas. Marque todos os painéis que você quer controlar.
- Arraste um painel pela alça para mudar a ordem.
- O lápis dá a um painel um nome e um ícone próprios. O nome no Home Assistant não muda. Quando painéis são adicionados, renomeados ou removidos no Home Assistant, o Alarmstrong se adapta sozinho. Um painel que você não marcou continua assim.

## Como usar o app

### A visão geral

![Visão geral](main.webp)

- Cada painel tem um cartão com seu estado: verde significa desarmado, azul armado, laranja um atraso e vermelho um alarme.
- Com os botões você escolhe o modo. São oferecidos os modos configurados para o painel no Alarmo.
- Com o sistema armado, você pode mudar diretamente para outro modo. Durante uma contagem regressiva ou um alarme, só há “Desarmar”.
- Toque no cartão para abrir a página de detalhes. Você também pode deslizar para o lado ou tocar nos pontos embaixo, que mostram o estado de cada painel na cor correspondente.
- Se você escolheu apenas um painel, já vê direto a página de detalhes dele.

### A página de detalhes

![Página de detalhes](detail.webp)

- Abaixo do estado ficam os sensores do painel: se estão abertos ou fechados e em quais modos o Alarmo os monitora.
- “Eventos recentes” expande o histórico dos últimos 7 dias, com o nome da pessoa, se o Alarmo souber.

### Digitar um código

![Teclado numérico](code.webp)

A necessidade de um código é definida no Alarmo, separadamente para armar, desarmar e mudar de modo. O Alarmstrong só o pede quando o Alarmo exige e nunca o salva.

### Sensores abertos

![Aviso de sensores abertos](open_sensors.webp)

Se uma janela ou porta aberta impedir de armar, o app indica os sensores. Feche-os e tente de novo, ou toque em “Armar mesmo assim”. Nesse caso, os sensores abertos não são monitorados. O Alarmo verifica os sensores de novo no fim do atraso de saída, então a mensagem também pode aparecer só nesse momento. Ela aparece apenas no dispositivo em que você armou.

### Painel mestre e áreas

Quando uma área dispara, o painel mestre do Alarmo também dispara. Se você desarmar só a área, o painel mestre continua disparado enquanto outra área estiver armada. O Alarmstrong então pergunta se você quer desarmar também o painel mestre. Na aba “Comportamento” você pode deixar isso automático. Desarmar o painel mestre sempre desarma todas as áreas.

## Atraso de entrada e alarme

![Alarme em tela cheia](alarm.webp)

- Se alguém entrar sem desarmar, começa o atraso de entrada. O celular avisa com som, vibração e uma contagem regressiva.
- Quando o alarme dispara, o celular toca com um som próprio e, se você quiser, mostra o alarme sobre a tela de bloqueio.
- Você pode parar o som no celular. O sistema de alarme em casa continua até você desarmar.

### Sons e comportamento

![Aba Comportamento](settings_behavior.webp)

- O aviso e o alarme têm cada um seu próprio som, que você pode escolher e testar.
- “Também no modo silencioso” toca o som no volume do alarme (despertador). No “Não perturbe”, os alarmes precisam estar permitidos para isso.
- “Mostrar sobre a tela de bloqueio” liga a tela quando o alarme dispara.

### Monitorar em segundo plano

Para que os avisos e alarmes cheguem com o app fechado, o Alarmstrong mantém aberta a conexão com o Home Assistant. Para isso, o Android mostra uma notificação silenciosa e permanente. Permita as notificações e desative a otimização de bateria para o Alarmstrong; caso contrário, um aviso pode chegar tarde demais. Seu celular precisa conseguir acessar o Home Assistant, também quando você está fora de casa.

Não confie apenas no celular: sem rede, com a bateria descarregada ou desligado, nenhum aviso chega. O app não substitui uma sirene.

## Compartilhar a configuração

![Aba Compartilhar](settings_share.webp)

- “Exportar” salva o endereço, o token e os painéis em um arquivo, criptografado com uma senha que você escolhe.
- “Importar” lê o arquivo em outro dispositivo. Depois, toque em “Salvar”.
- Dê o arquivo e a senha somente a quem pode controlar seu sistema de alarme. Os códigos de alarme nunca são incluídos.

## Widget

- Como widget, um painel também pode ser controlado pela tela inicial e, nos celulares que oferecem widgets ali, pela tela de bloqueio. Adicione um widget para cada painel que quiser. Ao adicioná-lo, você também escolhe o tema, a cor e a opacidade do cartão e a cor do texto. Os celulares Samsung não o oferecem na tela de bloqueio.
- Para adicioná-lo, mantenha pressionado um espaço livre da tela inicial, escolha “Widgets” e depois Alarmstrong.
- Se não for necessário um código e o celular estiver bloqueado, o widget pede para desbloqueá-lo antes de desarmar ou mudar de modo. Armar funciona na hora.
- Se sensores abertos impedirem de armar, o widget avisa. Toque na mensagem para vê-los e, se quiser, armar mesmo assim.
- Com o monitoramento em segundo plano ativado, o widget está sempre atualizado. Sem ele, mostra quando o estado foi conhecido pela última vez e pode ser atualizado com um toque.

<!-- Watch app: not on Google Play yet
## Relógio

![Alarmstrong no relógio](watch.webp)

- O Alarmstrong também está disponível para relógios com Wear OS. Não há nada para configurar no relógio: a conexão e os painéis vêm do celular.
- Você vê o estado, arma e desarma, com código se necessário. Deslize para o lado para mudar de painel.
- Se o relógio não conseguir acessar o Home Assistant sozinho, tudo passa pelo celular. Ele então mostra “Via celular”.
- O atraso de entrada e o alarme vibram no seu pulso. Esses avisos vêm do celular, então o monitoramento em segundo plano precisa estar ativado nele. Silenciar no relógio ou no celular interrompe os dois.
-->

## Se algo não funcionar

- Sem conexão: verifique o endereço e o token com “Testar conexão”. Se só funcionar em casa, o endereço não está acessível de fora.
- Nenhum painel encontrado: o Alarmo precisa estar instalado no Home Assistant e ter pelo menos um modo configurado.
- Os avisos chegam tarde ou não chegam: na aba “Comportamento”, verifique o monitoramento em segundo plano, as notificações e a otimização de bateria. Alguns fabricantes têm funções adicionais de economia de energia nas configurações do Android.
- “O Alarmo não permite esta ação”: o código não é válido para esta ação ou o modo não está configurado para o painel.

## Privacidade

O Alarmstrong não coleta dados e não contém publicidade. O token fica salvo de forma criptografada no seu dispositivo, e os códigos de alarme nunca são salvos. Abra a política completa com “Política de privacidade”, no final das configurações.
