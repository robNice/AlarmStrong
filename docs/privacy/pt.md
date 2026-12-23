# Política de privacidade

[العربية](ar.md) | [Dansk](da.md) | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | [Suomi](fi.md) | [Français](fr.md) | [Íslenska](is.md) | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | [Nederlands](nl.md) | [Polski](pl.md) | **Português** | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | [Svenska](sv.md) | [Türkçe](tr.md) | [Українська](uk.md)

## 1. Geral

O Alarmstrong controla um sistema de alarme Alarmo no Home Assistant. O programador não recolhe, guarda nem trata quaisquer dados pessoais dos utilizadores.

## 2. Comunicação de rede

A aplicação comunica apenas com o servidor do Home Assistant definido pelo utilizador. Transmite o que é necessário para controlar e vigiar o sistema de alarme: o token de acesso, comandos, um código de alarme introduzido e os estados e o histórico dos painéis e dos respetivos sensores.

Com um endereço https://, esta comunicação é encriptada. Com um endereço http://, não é; a aplicação avisa antes de um endereço desses ser usado.

Se a vigilância em segundo plano estiver ativada, a aplicação mantém esta ligação aberta enquanto está fechada.

## 3. Dados no dispositivo

- endereço do servidor do Home Assistant
- token de acesso, encriptado com uma chave do Android Keystore
- painéis escolhidos, com os seus nomes e ícones, o último estado conhecido dos painéis (para os widgets) e as definições da aplicação

Os códigos de alarme nunca são guardados. O histórico só é carregado para ser mostrado e não é guardado.

Uma configuração exportada contém o endereço, o token e os painéis, encriptados com a palavra-passe escolhida pelo utilizador. O utilizador decide onde o ficheiro é guardado e quem o recebe.

Se estiver emparelhado um relógio com o Alarmstrong, o telemóvel envia a esse relógio o endereço, o token, os painéis escolhidos e os avisos em curso através dos serviços do Google Play (Wear OS). Enquanto o relógio não conseguir aceder sozinho ao Home Assistant, os estados, os comandos e um código de alarme introduzido também seguem por esta via através do telemóvel. O relógio guarda o token encriptado e nunca guarda códigos de alarme.

## 4. Permissões

- Rede: ligação ao Home Assistant
- Notificações, apresentação em ecrã inteiro e vibração: aviso do atraso de entrada e de um alarme
- Serviço em primeiro plano, início após ligar o dispositivo, exceção à otimização da bateria: vigilância em segundo plano

## 5. Terceiros

A aplicação não contém ferramentas de análise nem publicidade. A hiperligação para o Ko-fi nas definições só abre o navegador após confirmação; aí aplica-se a política de privacidade do Ko-fi.

## 6. Alterações

Esta política de privacidade pode ser atualizada quando a aplicação ou os requisitos legais mudarem.

## 7. Contacto

Perguntas sobre privacidade: alarmstrong@robnice.de
