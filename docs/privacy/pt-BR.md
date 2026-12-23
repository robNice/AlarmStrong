# Política de privacidade

[العربية](ar.md) | [Dansk](da.md) | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | [Suomi](fi.md) | [Français](fr.md) | [Íslenska](is.md) | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | [Nederlands](nl.md) | [Polski](pl.md) | [Português](pt.md) | **Português (Brasil)** | [Русский](ru.md) | [Svenska](sv.md) | [Türkçe](tr.md) | [Українська](uk.md)

## 1. Geral

O Alarmstrong controla um sistema de alarme Alarmo no Home Assistant. O desenvolvedor não coleta, armazena nem trata dados pessoais dos usuários.

## 2. Comunicação de rede

O app se comunica somente com o servidor do Home Assistant definido pelo usuário. Ele transmite o que é necessário para controlar e monitorar o sistema de alarme: o token de acesso, comandos, um código de alarme digitado e os estados e o histórico dos painéis e de seus sensores.

Com um endereço https://, essa comunicação é criptografada. Com um endereço http://, não é; o app avisa antes que um endereço assim seja usado.

Se o monitoramento em segundo plano estiver ativado, o app mantém essa conexão aberta enquanto está fechado.

## 3. Dados no dispositivo

- endereço do servidor do Home Assistant
- token de acesso, criptografado com uma chave do Android Keystore
- painéis escolhidos, com seus nomes e ícones, o último estado conhecido dos painéis (para os widgets) e as configurações do app

Os códigos de alarme nunca são armazenados. O histórico só é carregado para exibição e não é armazenado.

Uma configuração exportada contém o endereço, o token e os painéis, criptografados com a senha escolhida pelo usuário. O usuário decide onde o arquivo fica salvo e quem o recebe.

Se um relógio com o Alarmstrong estiver pareado, o celular envia a esse relógio o endereço, o token, os painéis escolhidos e os avisos em andamento por meio do Google Play Services (Wear OS). Enquanto o relógio não conseguir acessar o Home Assistant sozinho, os estados, os comandos e um código de alarme digitado também seguem por esse caminho, passando pelo celular. O relógio armazena o token criptografado e nunca armazena códigos de alarme.

## 4. Permissões

- Rede: conexão com o Home Assistant
- Notificações, exibição em tela cheia e vibração: aviso do atraso de entrada e de um alarme
- Serviço em primeiro plano, início após ligar o aparelho, exceção à otimização de bateria: monitoramento em segundo plano

## 5. Terceiros

O app não contém ferramentas de análise nem publicidade. O link para o Ko-fi nas configurações só abre o navegador após confirmação; lá vale a política de privacidade do Ko-fi.

## 6. Alterações

Esta política de privacidade pode ser atualizada quando o app ou os requisitos legais mudarem.

## 7. Contato

Dúvidas sobre privacidade: alarmstrong@robnice.de
