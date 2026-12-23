# Ajuda

O Alarmstrong (pronuncia-se “Al Armstrong”) controla o seu sistema de alarme Alarmo no Home Assistant: ver o estado, armar, desarmar e receber avisos de um atraso de entrada ou de um alarme. A aplicação comunica diretamente com o seu Home Assistant, sem nenhum outro servidor pelo meio.

[toc] Conteúdo

## Configuração

Precisa de um Home Assistant com a integração Alarmo configurada. Tudo o resto é feito nas definições, que abre com a roda dentada no canto superior direito. As alterações só são aplicadas quando tocar em «Guardar».

### Ligação ao Home Assistant

![Separador Ligação](settings_connection.webp)

- URL do Home Assistant: o endereço que também abre no navegador, com http:// ou https:// e a porta, se necessário.
- Token de acesso de longa duração: crie-o no Home Assistant, no seu perfil, em «Segurança». O Home Assistant mostra-o apenas uma vez, por isso copie-o logo.
- «Testar ligação» verifica ambos e indica quantos painéis do Alarmo foram encontrados.
- O (i) junto aos campos explica-os em pormenor.

### Painéis e tema

![Separador Aparência](settings_display.webp)

- No separador «Aparência» escolhe um tema claro ou escuro, ou segue o do sistema.
- Por baixo estão os painéis do Alarmo. Um painel é uma única área ou o painel mestre, que reúne todas as áreas. Assinale todos os painéis que quer controlar.
- Arraste um painel pela pega para alterar a ordem.
- O lápis dá a um painel um nome e um ícone próprios. O nome no Home Assistant não muda. Quando são adicionados, renomeados ou removidos painéis no Home Assistant, o Alarmstrong adapta-se sozinho. Um painel que não assinalou continua assim.

## Utilizar a aplicação

### A vista geral

![Vista geral](main.webp)

- Cada painel tem um cartão com o seu estado: verde significa desarmado, azul armado, laranja um atraso e vermelho um alarme.
- Com os botões escolhe o modo. São apresentados os modos configurados para o painel no Alarmo.
- Com o sistema armado, pode mudar diretamente para outro modo. Durante uma contagem decrescente ou um alarme só existe «Desarmar».
- Toque no cartão para abrir a página de detalhes. Também pode deslizar para o lado ou tocar nos pontos em baixo, que mostram o estado de cada painel na respetiva cor.
- Se escolheu apenas um painel, vê logo a sua página de detalhes.

### A página de detalhes

![Página de detalhes](detail.webp)

- Por baixo do estado estão os sensores do painel: se estão abertos ou fechados e em que modos o Alarmo os vigia.
- «Eventos recentes» expande o histórico dos últimos 7 dias, com o nome da pessoa, se o Alarmo o souber.

### Introduzir um código

![Teclado numérico](code.webp)

A necessidade de um código é definida no Alarmo, em separado para armar, desarmar e mudar de modo. O Alarmstrong só o pede quando o Alarmo o exige e nunca o guarda.

### Sensores abertos

![Aviso de sensores abertos](open_sensors.webp)

Se uma janela ou porta aberta impedir de armar, a aplicação indica os sensores. Feche-os e tente de novo, ou toque em «Armar mesmo assim». Nesse caso, os sensores abertos não são vigiados. O Alarmo volta a verificar os sensores no fim do atraso de saída, por isso a mensagem também pode aparecer só nessa altura. Aparece apenas no dispositivo em que armou.

### Painel mestre e áreas

Quando uma área dispara, o painel mestre do Alarmo também dispara. Se desarmar apenas a área, o painel mestre continua disparado enquanto outra área estiver armada. O Alarmstrong pergunta então se quer desarmar também o painel mestre. No separador «Comportamento» pode definir que isso seja feito automaticamente. Desarmar o painel mestre desarma sempre todas as áreas.

## Atraso de entrada e alarme

![Alarme em ecrã inteiro](alarm.webp)

- Se alguém entrar sem desarmar, começa o atraso de entrada. O telemóvel avisa com som, vibração e uma contagem decrescente.
- Quando o alarme dispara, o telemóvel toca com um som próprio e, se quiser, mostra o alarme sobre o ecrã de bloqueio.
- Pode parar o som no telemóvel. O sistema de alarme em casa continua até o desarmar.

### Sons e comportamento

![Separador Comportamento](settings_behavior.webp)

- O aviso e o alarme têm cada um o seu som, que pode escolher e testar.
- «Também no modo silencioso» reproduz o som no volume de alarme (despertador). Em «Não incomodar», os alarmes têm de estar permitidos para isso.
- «Mostrar sobre o ecrã de bloqueio» liga o ecrã quando o alarme dispara.

### Vigiar em segundo plano

Para que os avisos e os alarmes cheguem com a aplicação fechada, o Alarmstrong mantém aberta a ligação ao Home Assistant. Para isso, o Android mostra uma notificação silenciosa e permanente. Permita as notificações e desative a otimização da bateria para o Alarmstrong; caso contrário, um aviso pode chegar demasiado tarde. O telemóvel tem de conseguir aceder ao Home Assistant, também quando está fora de casa.

Não confie apenas no telemóvel: sem rede, com a bateria vazia ou desligado, não chega nenhum aviso. A aplicação não substitui uma sirene.

## Partilhar a configuração

![Separador Partilhar](settings_share.webp)

- «Exportar» guarda o endereço, o token e os painéis num ficheiro, encriptado com uma palavra-passe à sua escolha.
- «Importar» lê o ficheiro noutro dispositivo. Depois, toque em «Guardar».
- Dê o ficheiro e a palavra-passe apenas a quem possa controlar o seu sistema de alarme. Os códigos de alarme nunca são incluídos.

## Widget

- Como widget, um painel também pode ser controlado a partir do ecrã principal e, nos telemóveis que aí permitem widgets, do ecrã de bloqueio. Adicione um widget para cada painel que quiser. Ao adicioná-lo, escolhe também o tema, a cor e a opacidade do cartão e a cor do texto. Os telemóveis Samsung não o disponibilizam no ecrã de bloqueio.
- Para o adicionar, mantenha premido um espaço livre do ecrã principal, escolha “Widgets” e depois Alarmstrong.
- Se não for necessário um código e o telemóvel estiver bloqueado, o widget pede para o desbloquear antes de desarmar ou mudar de modo. Armar funciona de imediato.
- Se houver sensores abertos que impeçam armar, o widget indica-o. Toque na mensagem para os ver e, se quiser, armar mesmo assim.
- Com a vigilância em segundo plano ligada, o widget está sempre atualizado. Sem ela, mostra quando o estado foi conhecido pela última vez e atualiza-se com um toque.

<!-- Watch app: not on Google Play yet
## Relógio

![Alarmstrong no relógio](watch.webp)

- O Alarmstrong também está disponível para relógios com Wear OS. Não há nada para configurar no relógio: a ligação e os painéis vêm do telemóvel.
- Vê o estado, arma e desarma, com código se necessário. Deslize para o lado para mudar de painel.
- Se o relógio não conseguir aceder sozinho ao Home Assistant, tudo passa pelo telemóvel. Mostra então «Via telemóvel».
- O atraso de entrada e o alarme vibram no pulso. Estes avisos vêm do telemóvel, por isso a vigilância em segundo plano tem de estar ativada lá. Silenciar no relógio ou no telemóvel para ambos.
-->

## Se algo não funcionar

- Sem ligação: verifique o endereço e o token com «Testar ligação». Se só funcionar em casa, o endereço não está acessível a partir do exterior.
- Nenhum painel encontrado: o Alarmo tem de estar instalado no Home Assistant e ter pelo menos um modo configurado.
- Os avisos chegam tarde ou não chegam: no separador «Comportamento», verifique a vigilância em segundo plano, as notificações e a otimização da bateria. Alguns fabricantes têm funções adicionais de poupança de energia nas definições do Android.
- «O Alarmo não permite esta ação»: o código não é válido para esta ação ou o modo não está configurado para o painel.

## Privacidade

O Alarmstrong não recolhe dados e não contém publicidade. O token é guardado de forma encriptada no seu dispositivo e os códigos de alarme nunca são guardados. Abra a política completa com «Política de privacidade», no fundo das definições.
