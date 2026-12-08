RECOVERYFIT | IFB | Programação Orientada a Objetos
Versão 1.0 - candidata a validação local

REQUISITOS
JDK 17 ou superior, Apache NetBeans com suporte Maven (ou Maven 3 instalado), internet no primeiro download das dependências.

NETBEANS (Windows ou Linux)
1. Extraia o ZIP completamente. Não abra os arquivos dentro do ZIP.
2. No NetBeans, File > Open Project, selecione RecoveryFit (pasta com pom.xml).
3. Aguarde a resolução das dependências Maven e escolha JDK 17 ou superior.
4. Clique com o botão direito no projeto > Clean and Build. Depois Run.
5. A classe inicial é br.edu.ifb.principal.Main.

TERMINAL (na pasta que contém pom.xml)
    mvn clean package
    mvn compile exec:java
O JAR padrão não contém as dependências; execute via Maven/NetBeans.

BANCO
Por padrão recoveryfit.db fica na pasta de trabalho do processo (execute na raiz do projeto). O sistema cria a estrutura se estiver ausente, sem apagar dados. O banco enviado inicialmente está vazio.
Para demonstrar: feche o aplicativo, faça backup de recoveryfit.db e copie banco/recoveryfit_demo.db para recoveryfit.db na raiz. As datas do banco demo foram criadas na geração do pacote; para datas atualizadas, execute estrutura.sql e dados_exemplo.sql em um banco vazio via DB Browser for SQLite. Nunca execute dados_exemplo.sql em banco de produção ou mais de uma vez no mesmo banco.
Para voltar a vazio: feche o programa, faça backup e renomeie recoveryfit.db; a próxima execução cria um novo banco.
Pode escolher caminho absoluto de banco com a propriedade Java recoveryfit.db (-Drecoveryfit.db=C:/caminho/recoveryfit.db na execução Maven).

MÓDULOS
Pacientes, fisioterapeutas, agendamentos, tratamentos, exercícios, equipamentos e relatórios. Selecione uma linha para editar ou excluir. Cancelar sessão mantém o histórico. Relatórios usam filtros opcionais.

POSSÍVEIS ERROS
No suitable driver: confira dependência org.xerial:sqlite-jdbc no Maven e conexão para download inicial.
Erro de gravação: confira permissões na pasta do banco e feche outros programas que estejam editando o arquivo.
Banco diferente entre execuções: confira pasta de trabalho ou configure a propriedade de caminho absoluto.
Registro duplicado/vínculo: verifique registro profissional, horário e sessões associadas.

LIMITAÇÕES
Telas Swing foram construídas por código, com initComponents(), sem .form. O editor visual do NetBeans não foi utilizado nem validado. O código foi compilado com javac; Maven e JDBC ainda exigem validação local. Não use dados clínicos reais; este é um protótipo acadêmico, sem autenticação ou controles de privacidade para produção.
O vídeo e o link devem ser produzidos pelo grupo. Consulte documentacao/RelatorioTestes.txt.

TESTE AUTOMATIZADO JDBC (usa banco temporário):
    mvn test-compile exec:java -Dexec.mainClass=br.edu.ifb.TesteIntegracao -Dexec.classpathScope=test
