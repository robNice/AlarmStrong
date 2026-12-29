# Ajuda

O Alarmstrong (pronuncia-se “Al Armstrong”) controla seu sistema de alarme Alarmo no Home Assistant. O app mostra o estado do sistema e permite armá-lo ou desarmá-lo. O celular avisa você quando começa um atraso de entrada ou quando um alarme dispara. Para isso, o app se conecta diretamente ao seu Home Assistant e não usa nenhum outro servidor.

[toc] Conteúdo

## Configuração

Você precisa de um Home Assistant com a integração Alarmo configurada. Todo o resto é feito nas configurações, que você abre com a engrenagem no canto superior direito. As alterações só valem depois que você toca em “Salvar”.

### Conexão com o Home Assistant

![Aba Conexão](settings_connection.webp)

- URL do Home Assistant: o endereço que você também abre no navegador, com http:// ou https:// e a porta, se necessário.
- Token de acesso de longa duração: crie-o no Home Assistant, no seu perfil, em “Segurança”. Copie-o na hora, porque o Home Assistant o mostra apenas uma vez. O usuário não precisa de direitos de administrador para isso.
- “Testar conexão” verifica os dois e informa quantos painéis do Alarmo foram encontrados. Se você alterou um dos dois, o app também verifica a conexão quando você toca em “Salvar” e só salva se ela funcionar.
- Você encontra uma explicação detalhada dos campos no (i) ao lado de cada um.

### Painéis e tema

![Aba Aparência](settings_display.webp)

- Na aba “Aparência” você escolhe um tema claro ou escuro, ou segue o do sistema.
- Abaixo ficam os painéis do Alarmo. Um painel é uma única área ou o painel mestre, que reúne todas as áreas. Marque todos os painéis que você quer controlar.
- Arraste um painel pela alça para mudar a ordem.
- Com o lápis você pode dar a um painel um nome e um ícone próprios. O nome no Home Assistant não muda. Quando painéis são adicionados, renomeados ou removidos no Home Assistant, o Alarmstrong acompanha a mudança automaticamente. Um painel que você não marcou continua assim.

## Como usar o app

### A visão geral

![Visão geral](main.webp)

- Cada painel tem um cartão cuja cor mostra o estado. Verde significa desarmado e azul significa armado, enquanto laranja indica um atraso e vermelho, um alarme.
- Com os botões você escolhe um dos modos que estão configurados para o painel no Alarmo.
- Com o sistema armado, você pode mudar diretamente para outro modo. Durante uma contagem regressiva ou um alarme, só há “Desarmar”.
- Toque no cartão para abrir a página de detalhes. Você também pode deslizar para o lado ou tocar nos pontos embaixo, que também mostram o estado de cada painel pela cor.
- Se você escolheu apenas um painel, já vê direto a página de detalhes dele.

### A página de detalhes

![Página de detalhes](detail.webp)

- Abaixo do estado você encontra os sensores do painel. Dá para ver se estão abertos ou fechados e em quais modos o Alarmo os monitora.
- “Eventos recentes” expande o histórico dos últimos 7 dias. Se o Alarmo souber quem operou o sistema, o nome também aparece.

### Sensores no histórico

“Eventos recentes” mostra quando um painel foi armado ou desarmado e quando houve um alarme. No caso de um alarme, também aparece o sensor que o disparou. Você também pode ativar o histórico detalhado de sensores específicos. Assim, você vê, por exemplo, quando uma porta foi aberta e fechada ou quando um movimento foi detectado. Por padrão, isso fica desativado. Você ativa para cada sensor que quiser com uma etiqueta no Home Assistant:

- No Home Assistant, abra “Configurações > Áreas, etiquetas e zonas” e crie uma etiqueta com o nome exato “Alarmstrong History”.
- Abra o sensor e adicione a etiqueta nas configurações dele. Ela precisa estar na própria entidade, porque uma etiqueta no dispositivo não conta.
- O app aplica a mudança na hora e mostra o sensor em todos os celulares que usam este Home Assistant. Se você remover a etiqueta, o sensor some do histórico de novo.
- Se um sensor foi configurado em YAML sem “unique_id”, o Home Assistant não consegue dar uma etiqueta a ele. Nesse caso, adicione primeiro um “unique_id”.
- O próprio Home Assistant continua registrando todos os sensores, não importa o que o app mostra. Se você não quiser isso, exclua-os do registro no Home Assistant.

### Digitar um código

![Teclado numérico](code.webp)

É no Alarmo que você decide se é necessário um código para armar, para desarmar ou para mudar de modo. O Alarmstrong só o pede quando o Alarmo exige. O código não é salvo.

### Sensores abertos

![Aviso de sensores abertos](open_sensors.webp)

Se uma janela ou porta aberta impedir de armar, o app mostra quais sensores estão causando o problema. Você pode fechá-los e tentar de novo, ou tocar em “Armar mesmo assim”. Nesse caso, os sensores abertos não são monitorados. Como o Alarmo verifica os sensores de novo no fim do atraso de saída, pode ser que a mensagem só apareça nesse momento. Ela aparece apenas no dispositivo em que você armou.

### Painel mestre e áreas

Quando uma área dispara um alarme, o painel mestre do Alarmo também sempre dispara. Se depois você desarmar só a área, o painel mestre continua disparado enquanto outra área estiver armada. Nesse caso, o Alarmstrong pergunta se você quer desarmar também o painel mestre. Com uma configuração na aba “Comportamento”, você pode fazer com que isso aconteça automaticamente. Quando você desarma o painel mestre, todas as áreas são desarmadas junto com ele.

## Atraso de entrada e alarme

![Alarme em tela cheia](alarm.webp)

- Se alguém entrar em casa enquanto o sistema estiver armado, começa o atraso de entrada. O celular então toca um som de aviso, vibra e mostra uma contagem regressiva.
- Quando o alarme dispara, o celular toca com um som diferente. Se você quiser, o alarme também é mostrado sobre a tela de bloqueio. Você pode ativar o mesmo para o atraso de entrada e sua contagem regressiva.
- Você pode parar o som no celular. Mesmo assim, o alarme em casa continua até você desarmar o sistema.

### Sons e comportamento

![Aba Comportamento](settings_behavior.webp)

- Você pode escolher e testar um som diferente para o aviso e para o alarme.
- “Também no modo silencioso” toca o som no volume do alarme (despertador). No “Não perturbe”, os alarmes precisam estar permitidos para isso.
- “Mostrar sobre a tela de bloqueio” liga a tela durante o atraso de entrada ou quando o alarme dispara. Você pode definir isso separadamente para cada caso.

### Monitorar em segundo plano

Para que os avisos e alarmes cheguem com o app fechado, o Alarmstrong mantém aberta a conexão com o Home Assistant. Para isso, o Android mostra uma notificação silenciosa e permanente. Para que nenhum aviso chegue tarde demais, permita as notificações e desative a otimização de bateria para o Alarmstrong. Além disso, seu celular precisa conseguir acessar o Home Assistant quando você está fora de casa.

Por favor, não confie apenas no celular. Se ele estiver sem rede, com a bateria descarregada ou desligado, você não receberá nenhum aviso. Por isso, o app não substitui uma sirene.

## Compartilhar a configuração

![Aba Compartilhar](settings_share.webp)

- “Exportar” salva o endereço, o token e os painéis em um arquivo que é criptografado com uma senha que você escolhe.
- “Importar” lê o arquivo em outro dispositivo. Depois, toque em “Salvar”.
- Dê o arquivo e a senha somente a quem pode controlar seu sistema de alarme. Seus códigos de alarme não são incluídos no arquivo.

## Widget

- Com um widget você pode controlar um painel diretamente pela tela inicial. Se o seu celular permitir widgets na tela de bloqueio, você também pode usá-lo ali. Nos celulares Samsung, isso não é possível. Você adiciona um widget separado para cada painel e pode definir o tema, a cor do texto e a cor e a opacidade do cartão.
- Para adicioná-lo, mantenha pressionado um espaço livre da tela inicial, escolha “Widgets” e depois Alarmstrong.
- Se não for necessário um código e o celular estiver bloqueado, você precisa desbloqueá-lo antes de poder desarmar ou mudar de modo com o widget. Armar também funciona com o celular bloqueado.
- Se sensores abertos impedirem de armar, o widget mostra uma mensagem. Toque nela para ver quais são esses sensores. Dali você também pode armar mesmo assim.
- Enquanto o monitoramento em segundo plano estiver ativado, o widget está sempre atualizado. Caso contrário, ele mostra de quando é o estado, e você pode tocar nele para atualizar.

<!-- Watch app: not on Google Play yet
## Relógio

![Alarmstrong no relógio](watch.webp)

- O Alarmstrong também está disponível para relógios com Wear OS. Você não precisa configurar nada no relógio, porque ele recebe a conexão e os painéis do celular.
- O relógio mostra o estado do sistema e permite armá-lo ou desarmá-lo. Se for necessário um código, você o digita no relógio. Deslize para o lado para mudar de painel.
- Se o relógio não conseguir acessar o Home Assistant sozinho, ele usa a conexão do celular e mostra “Via celular”.
- O relógio vibra durante um atraso de entrada e quando o alarme dispara. Como esses avisos vêm do celular, o monitoramento em segundo plano precisa estar ativado nele. Se você silenciar um dos dois dispositivos, o outro também fica em silêncio.
-->

## Se algo não funcionar

- Sem conexão: verifique o endereço e o token com “Testar conexão”. Se só funcionar em casa, o endereço não está acessível de fora.
- Nenhum painel encontrado: o Alarmo precisa estar instalado no Home Assistant e ter pelo menos um modo configurado.
- Os avisos chegam tarde ou não chegam: na aba “Comportamento”, verifique o monitoramento em segundo plano, as notificações e a otimização de bateria. Alguns fabricantes têm funções adicionais de economia de energia nas configurações do Android.
- “O Alarmo não permite esta ação”: o código não é válido para esta ação ou o modo não está configurado para o painel.

## Privacidade

O Alarmstrong não coleta dados e não contém publicidade. Seu token fica salvo de forma criptografada no seu dispositivo. O app não salva os códigos de alarme. Você encontra a política completa em “Política de privacidade”, no final das configurações.
