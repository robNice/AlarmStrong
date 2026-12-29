# Ajuda

O Alarmstrong (pronuncia-se “Al Armstrong”) controla o seu sistema de alarme Alarmo no Home Assistant. A aplicação mostra-lhe o estado do sistema e permite-lhe armá-lo ou desarmá-lo. O telemóvel avisa-o quando começa um atraso de entrada ou quando um alarme dispara. Para isso, a aplicação liga-se diretamente ao seu Home Assistant e não utiliza quaisquer outros servidores.

[toc] Conteúdo

## Configuração

Precisa de um Home Assistant com a integração Alarmo configurada. Tudo o resto é feito nas definições, que abre com a roda dentada no canto superior direito. As alterações só são aplicadas quando tocar em «Guardar».

### Ligação ao Home Assistant

![Separador Ligação](settings_connection.webp)

- URL do Home Assistant: o endereço que também abre no navegador, com http:// ou https:// e a porta, se necessário.
- Token de acesso de longa duração: crie-o no Home Assistant, no seu perfil, em «Segurança». Copie-o logo, porque o Home Assistant mostra-o apenas uma vez. O utilizador não precisa de direitos de administrador para isso.
- «Testar ligação» verifica ambos e indica quantos painéis do Alarmo foram encontrados. Se tiver alterado um dos dois, a aplicação também verifica a ligação quando tocar em «Guardar» e só guarda se esta funcionar.
- Encontra uma explicação pormenorizada dos campos no (i) ao lado de cada um.

### Painéis e tema

![Separador Aparência](settings_display.webp)

- No separador «Aparência» escolhe um tema claro ou escuro, ou segue o do sistema.
- Por baixo estão os painéis do Alarmo. Um painel é uma única área ou o painel mestre, que reúne todas as áreas. Assinale todos os painéis que quer controlar.
- Arraste um painel pela pega para alterar a ordem.
- Com o lápis pode dar a um painel um nome e um ícone próprios. O nome no Home Assistant não muda. Quando são adicionados, renomeados ou removidos painéis no Home Assistant, o Alarmstrong assume a alteração automaticamente. Um painel que não assinalou continua assim.

## Utilizar a aplicação

### A vista geral

![Vista geral](main.webp)

- Cada painel tem um cartão cuja cor indica o estado. Verde significa desarmado e azul significa armado, enquanto laranja indica um atraso e vermelho um alarme.
- Com os botões escolhe um dos modos que estão configurados para o painel no Alarmo.
- Com o sistema armado, pode mudar diretamente para outro modo. Durante uma contagem decrescente ou um alarme só existe «Desarmar».
- Toque no cartão para abrir a página de detalhes. Também pode deslizar para o lado ou tocar nos pontos em baixo, que mostram igualmente o estado de cada painel através da cor.
- Se escolheu apenas um painel, vê logo a sua página de detalhes.

### A página de detalhes

![Página de detalhes](detail.webp)

- Por baixo do estado encontra os sensores do painel. Pode ver se estão abertos ou fechados e em que modos o Alarmo os vigia.
- «Eventos recentes» expande o histórico dos últimos 7 dias. Se o Alarmo souber quem utilizou o sistema, o nome também é apresentado.

### Sensores no histórico

Os «Eventos recentes» mostram quando um painel foi armado ou desarmado e quando houve um alarme. No caso de um alarme, também é apresentado o sensor que o acionou. Também pode ativar o histórico detalhado de sensores individuais. Nesse caso, vê igualmente, por exemplo, quando uma porta foi aberta e fechada ou quando foi detetado movimento. Por predefinição, está desativado. Ative-o para cada sensor pretendido com uma etiqueta no Home Assistant:

- No Home Assistant, abra «Definições > Áreas, etiquetas e zonas» e crie uma etiqueta com o nome exato «Alarmstrong History».
- Abra o sensor e adicione a etiqueta nas respetivas definições. Tem de estar na própria entidade, porque uma etiqueta no dispositivo não conta.
- A aplicação assume a alteração de imediato e mostra o sensor em todos os telemóveis que utilizam este Home Assistant. Se remover a etiqueta, o sensor volta a desaparecer do histórico.
- Se um sensor foi configurado em YAML sem «unique_id», o Home Assistant não lhe pode atribuir uma etiqueta. Nesse caso, adicione primeiro um «unique_id».
- O próprio Home Assistant continua a registar todos os sensores, independentemente do que a aplicação mostra. Se não quiser isso, exclua-os do registo no Home Assistant.

### Introduzir um código

![Teclado numérico](code.webp)

É no Alarmo que decide se é necessário um código para armar, para desarmar ou para mudar de modo. O Alarmstrong só o pede quando o Alarmo o exige. O código não é guardado.

### Sensores abertos

![Aviso de sensores abertos](open_sensors.webp)

Se uma janela ou porta aberta impedir de armar, a aplicação mostra-lhe quais são os sensores em causa. Pode fechá-los e tentar de novo, ou tocar em «Armar mesmo assim». Nesse caso, os sensores abertos não são vigiados. Como o Alarmo volta a verificar os sensores no fim do atraso de saída, é possível que a mensagem só apareça nessa altura. Aparece apenas no dispositivo em que armou.

### Painel mestre e áreas

Quando uma área dispara um alarme, o painel mestre do Alarmo também dispara sempre. Se depois desarmar apenas a área, o painel mestre continua disparado enquanto outra área estiver armada. Nesse caso, o Alarmstrong pergunta se quer desarmar também o painel mestre. Com uma definição no separador «Comportamento», pode fazer com que isso aconteça automaticamente. Quando desarma o painel mestre, todas as áreas são desarmadas com ele.

## Atraso de entrada e alarme

![Alarme em ecrã inteiro](alarm.webp)

- Se alguém entrar em casa com o sistema armado, começa o atraso de entrada. O telemóvel reproduz então um som de aviso, vibra e mostra uma contagem decrescente.
- Quando o alarme dispara, o telemóvel toca com um som diferente. Se quiser, o alarme também é mostrado sobre o ecrã de bloqueio. Pode ativar o mesmo para o atraso de entrada e a respetiva contagem decrescente.
- Pode parar o som no telemóvel. Ainda assim, o alarme em casa continua até desarmar o sistema.

### Sons e comportamento

![Separador Comportamento](settings_behavior.webp)

- Pode escolher e testar um som diferente para o aviso e para o alarme.
- «Também no modo silencioso» reproduz o som no volume de alarme (despertador). Em «Não incomodar», os alarmes têm de estar permitidos para isso.
- «Mostrar sobre o ecrã de bloqueio» liga o ecrã durante o atraso de entrada ou quando o alarme dispara. Pode definir isto em separado para cada caso.

### Vigiar em segundo plano

Para que os avisos e os alarmes cheguem com a aplicação fechada, o Alarmstrong mantém aberta a ligação ao Home Assistant. Para isso, o Android mostra uma notificação silenciosa e permanente. Para que nenhum aviso chegue demasiado tarde, permita as notificações e desative a otimização da bateria para o Alarmstrong. Além disso, o telemóvel tem de conseguir aceder ao Home Assistant quando está fora de casa.

Por favor, não confie apenas no telemóvel. Se este não tiver rede, ficar sem bateria ou estiver desligado, não receberá nenhum aviso. Por isso, a aplicação não substitui uma sirene.

## Partilhar a configuração

![Separador Partilhar](settings_share.webp)

- «Exportar» guarda o endereço, o token e os painéis num ficheiro que é encriptado com uma palavra-passe à sua escolha.
- «Importar» lê o ficheiro noutro dispositivo. Depois, toque em «Guardar».
- Dê o ficheiro e a palavra-passe apenas a quem possa controlar o seu sistema de alarme. Os seus códigos de alarme não são incluídos no ficheiro.

## Widget

- Com um widget pode controlar um painel diretamente a partir do ecrã principal. Se o seu telemóvel permitir widgets no ecrã de bloqueio, também o pode usar aí. Nos telemóveis Samsung, isto não é possível. Adiciona-se um widget separado para cada painel, e em cada um pode definir o tema, a cor do texto e a cor e a opacidade do cartão.
- Para o adicionar, mantenha premido um espaço livre do ecrã principal, escolha “Widgets” e depois Alarmstrong.
- Se não for necessário um código e o telemóvel estiver bloqueado, tem de o desbloquear antes de poder desarmar ou mudar de modo com o widget. Armar também funciona com o telemóvel bloqueado.
- Se houver sensores abertos que impeçam armar, o widget mostra uma mensagem. Toque nela para ver quais são os sensores em causa. A partir daí, também pode armar mesmo assim.
- Enquanto a vigilância em segundo plano estiver ligada, o widget está sempre atualizado. Caso contrário, mostra de quando é o estado, e pode tocar nele para o atualizar.

<!-- Watch app: not on Google Play yet
## Relógio

![Alarmstrong no relógio](watch.webp)

- O Alarmstrong também está disponível para relógios com Wear OS. Não precisa de configurar nada no relógio, porque este recebe a ligação e os painéis do telemóvel.
- O relógio mostra o estado do sistema e permite-lhe armá-lo ou desarmá-lo. Se for necessário um código, introduz-se no relógio. Deslize para o lado para mudar de painel.
- Se o relógio não conseguir aceder sozinho ao Home Assistant, utiliza a ligação do telemóvel e mostra «Via telemóvel».
- O relógio vibra durante um atraso de entrada e quando o alarme dispara. Como estes avisos vêm do telemóvel, a vigilância em segundo plano tem de estar ativada lá. Se silenciar um dos dois dispositivos, o outro também fica em silêncio.
-->

## Se algo não funcionar

- Sem ligação: verifique o endereço e o token com «Testar ligação». Se só funcionar em casa, o endereço não está acessível a partir do exterior.
- Nenhum painel encontrado: o Alarmo tem de estar instalado no Home Assistant e ter pelo menos um modo configurado.
- Os avisos chegam tarde ou não chegam: no separador «Comportamento», verifique a vigilância em segundo plano, as notificações e a otimização da bateria. Alguns fabricantes têm funções adicionais de poupança de energia nas definições do Android.
- «O Alarmo não permite esta ação»: o código não é válido para esta ação ou o modo não está configurado para o painel.

## Privacidade

O Alarmstrong não recolhe dados e não contém publicidade. O seu token é guardado de forma encriptada no seu dispositivo. A aplicação não guarda os códigos de alarme. Encontra a política completa em «Política de privacidade», no fundo das definições.
