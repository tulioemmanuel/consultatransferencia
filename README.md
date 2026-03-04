# Aplicação

## Primeiro Momento
- Eu fiz a aplicação em um primeiro momento da maneira mais simples que eu conheço bem direto para já realizar os testes e alcançar as expectativas do teste
- Padrões de Código como Facade ( para acesso a banco de dados ), Strategy e Adataper não foram explorados nesse primeiro momento cujo objetivo era de fato fazer a coisa funcionar como deveria
- A requisição chega e passa por uma série de validações
- Após as validações ela é passada para um método especifico que simula múltiplos Retries e em caso de falha coloca em uma fila de reprocessamento ( Isso em uma V1 )
- Classe DTO padronizada para retorno de código http, mensagens e erros
- Exceções especializadas para erros especificos
- É valido notar e foi feito deliberadamente que, todo o código no primeiro momento foi feito de forma totalmente manual intencionalmente a mérito de entendimento integral do problema a ser resolvido

## Segundo momento
- A partir do segundo commit, comecei a fazer o uso de um assistente de IA para geração de código ( Cursor )
- O objetivo é demonstrar como utilizo na prática ferramentas dessa natureza no meu dia a dia
- Com o Cursor eu gerei os testes unitarios somente do que compete à camada de negócio visto que tudo envolta serve de apoio e não teria um valor essêncial ao problema em mãos
- Os testes revolvem a casos que não sejam do "caminho feliz", pois na primeira implementação, forcei o código a tomar tal caminho

## Terceiro momento
- Com a aplicação funcional e atendendo aos requisitos, teste unitários básicos implementados, solicitei ao Cursor para a migração da mesma aplicação para um padrão de estrutura de projetos que seja "Clean Architecture"
- Eu não utilizei padrões de projeto no primeiro momento pois já estava ciente que essa arquitetura necessáriamente se utiliza de alguns (Proxy, Adapter, o Spring usa muitos Decorator e Singletons )
- Feita a migração a bateria de testes no Postman foi refeita e a aplicação se comportou do mesma maneira

# Arquitetura

- Na parte de desenho da solução na AWS, não quis complicar muito, mas segui algumas decisões que não foram implementadas no código Java totalmente.
- Decidi por uma arquitetura enxuta porém que atende aos requisitos
- O Network Load Balancer foi escolhido no lugar do ALB devido aà restrição da resposta ser muito curta ( claro que isso pode ser alcançado de maneira lógica no código ), e o NLB é preferido nesses casos
- O NBL aponta para um Auto Scaling Group que por sua véz gerencia o serviço ECS responsável pelos containers da aplicação e aqui já temos um padrão de Circuit Breaker que o ASG já da de presente para nós
- Nesse caso eu quis mudar a abordagem da arquitura da aplicação para atender aos requisitos e ilustrar que toda requisição que chega ja entra em uma fila de processamento/reprocessamento
- Então em um primeiro momento o intento de transferência chega e já é registrado no banco de dados pelo container, com status e todas informações necessárias
- Esse intento é passado para a fila de processamento/reprocessamento que por sua vez é processado por um lambda especializado nisso, e em toda situação de resposta bem sucedida ou não do bacen, que é escrito em um SNS e outro lambda é notificado e responsável por atualizar ou não o status de dada transferência
- Existe um scheduler que chama a execução do lambda periódicamente
- O banco de dados eu escolhi um RDS MySQL mesmo, apesar do custo de um RDS poder ficar alto, nesse caso a tendencia da aplicação é crescer e não ser somente um repassador de informações então acredito que vale a pena
- Não vi a necessidade de cache, apesar que possa ser utilizado, para otimizar uma coisa ou outra ( clientes recorrentes ), ou possa substituir a fila ( Redis tem esse recurso )
- O padrão sidecar é utilizado nos containers para Logging e Observabilidade
- Em suma quis ser bem reto e direto, alterando um pouco a proposta inicial da aplicação Java, mais para explorar outras coisas e levantar a discussão que não existe uma bala de prata

---

# Diagrama de arquitetura

![Diagrama de arquitetura](architecture.PNG)