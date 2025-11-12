# Apresentação prática threads em Java

Threads são linhas de execução independentes que podem ocorrer ao mesmo tempo em um programa. Ao contrário de aplicações "normais", as threads permitem que visualmente o usuário tenhha a impressão de que duas ou mais coisas estão ocorrendo ao mesmo tempo, enquanto na verdade o processador está alternando rapidamente entre suas tarefas.<sup>1</sup>

## Exercício 1: ThreadRace

- Analise o código do programa [ThreadRace.java](https://raw.githubusercontent.com/AndreaInfUFSM/elc117-2025b/main/classes/28/src/ThreadRace.java).

- Observe que este programa cria 2 threads concorrentes que representam animais em uma corrida: Rabbit e Turtle. O programa usa `extends Thread` e `implements Runnable`, conforme explicado nesta aula.

- Compile o programa ThreadRace.java.

- Execute o programa mais de uma vez, observando as saídas. Você conseguiu notar o **não-determinismo** característico da execução concorrente?

<strong>reposta/considerações:</strong> o não-determinismo se dá pois em Java, cada thread tem seu fluxo de execução, contudo, a memória é compartilhada com as outras. O sistema operacional decide quem e quando vai ser rodado, logo, o mesmo pode agendar as threads de diferentes maneiras conforme a necessidade momentânea, causando saídas diferentes.<sup>1</sup>

Vale destacar o funcionamento do `extends Thread` e `implements Runnable`, pois na prática eles não tem diferença, com o primeiro herdando diretamente de Thread (o coelho), enquanto o segundo implementa a interface Runnable (a tartaruga). A diferença se dá quando você vai executar os dois, já que o coelho extende a thread, ele pode ser executado diretamente com `.start()`, porque já é uma thread, enquanto a tartaruga sabe o que fazer quando for executada por uma, mas precisa de uma variável da classe Thread para funcionar.
Adendo: em Java, não há herança múltipla, então o coelho não poderia herdar de outra classe (exemplo: coelho não poderia herdar de animal), isso vai ser relevante no exercício 3.

![ThreadRace](src/static/ThreadRace.gif)

## Exercício 2: AnotherThreadRace

- Copie o programa ThreadRace.java para um arquivo nomeado AnotherThreadRace.java e renomeie a classe principal para AnotherThreadRace.

- Acrescente uma terceira classe de animal à corrida e ajuste o método main para executar o novo animal em uma nova thread. Para isso, você poderá criar uma classe derivada de Thread (como foi feito na classe Rabbit) ou implementar a interface Runnable (como foi feito na classe Turtle).

<strong>reposta/considerações:</strong> adicionei duas classes, uma usando a derivada de Thread e a outra implementando Runnable. Tentei colocar algumas coisas levemente diferentes, só pra não ficarem idênticas, mas nada demais.

![AnotherThreadRace](src/static/AnotherThreadRace.gif)

## Exercício 3: BetterThreadRace

- Observe que os métodos run() são muito semelhantes no código fornecido. Ou seja, há redundâncias nas classes dos animais, o que é indesejável.

- Resolva este problema criando um novo programa em um arquivo BetterThreadRace.java, contendo uma classe base (super-classe) AnimalRunner, da qual serão derivadas as 3 classes de animais. Faça as modificações necessárias para que o novo programa funcione como o anterior.

- Extra: pesquise sobre **lambda expressions** e **functional interfaces** em Java, para abreviar o código que especifica o que as threads irão executar. Isso é programação funcional, do jeito Java :-)

<strong>reposta/considerações:</strong> nesse exercício, é basicamente criar uma classe animal (AnimalRunner) que vai ser extendida para os animais específicos, e nela implementar o método <i>run</i>, que será usado por todos, diferenciando apenas na maneira como o animal corre (lento, rápido, etc), no método abstrato <i>runAnimal()</i>, assim, evita-se redundância e aproveita-se a POO.

Além disso, a declaração `protected abstract void runAnimal();` é importante de se salientar, pois utiliza o protected, e não o <i>private</i>, pois as subclasses precisarão implementar o método de acordo como desejarem, logo precisam acessar o método, o que não seria possível com private, que não permite nem que sublcasses acessem. Também, o uso de `super(name)` para se referir a classe super, que contém o atributo nome que os animais herdam.

Já sobre as <i>lambda expressions</i> e <i>functional interfaces</i> eu preferi não utilizá-las nesse exercício, por ele ser simples demais, contudo, poderia evitar-se de criar classes, usando uma interface funcional, que receberá os parâmetros de cada thread e aplicará em um método abstrato.<sup>2 e 3</sup>

código que poderia substituir todo o BetterThreadRace.java:

```java
@FunctionalInterface
interface RaceTask {
    void run(String name, String speed);
}

public class BetterThreadRace {
    public static void main(String[] args) {

        RaceTask race = (name, speed) -> {
            System.out.println(name + " is at the start of the race!");
            for (int pos = 10; pos > 0; pos--) {
                System.out.println(name + " is running " + speed + ", position " + pos);
                try { Thread.sleep(200); } catch (InterruptedException e) { }
            }
            System.out.println(name + " finished the race!");
        };

        Thread rabbit = new Thread(() -> race.run("Snowball", "fast"));
        Thread turtle = new Thread(() -> race.run("Donatello", "slow"));

        rabbit.start();
        turtle.start();
    }
}
```

![BetterThreadRace](src/static/BetterThreadRace.gif)

## Exercício 4: MandelbrotGenerator

Nesta parte da prática, você vai explorar OO e concorrência em fractais de Mandelbrot!

![Mandelbrot](src/MandelbrotGenerator/mandelbrot_multi_thread.png)

- Obtenha os códigos [MandelbrotGenerator.java](https://raw.githubusercontent.com/AndreaInfUFSM/elc117-2025b/main/classes/28/src/MandelbrotGenerator.java) e [TestMandelbrotGenerator.java](https://raw.githubusercontent.com/AndreaInfUFSM/elc117-2025b/main/classes/28/src/TestMandelbrotGenerator.java).

- Na classe MandelbrotGenerator, você encontra uma implementação sequencial e uma implementação concorrente da geração de uma imagem. Matematicamente, o cálculo de cada pixel não depende de valores de outros pixels, por isso esse problema se presta bem para o uso de programação concorrente/paralela.

- Compile e execute o programa, observando as imagens geradas e possíveis diferenças nos tempos de execução. Existe algum indício de threads trabalhando ao mesmo tempo (em paralelo)?

- Gere outras imagens, variando parâmetros (tamanho da imagem, centro, zoom, iterações, número de threads).

<strong>reposta/considerações:</strong> primeira coisa perceptível ao executar o código é que a geração <i>single-threaded</i> teve o dobro de tempo de execução do que a <i>dual-threaded</i>, o que faz sentido lógico, pois estamos duplicando o número de threads que executam a tarefa, utilizando o processador de maneira mais eficaz.

![tempoMandelbrot](src/static/image.png)

Com 8 threads, o desempenho foi cerca de 4,76x melhor, seguindo a Lei dos Rendimentos Decrescentes, que afirma que não há como melhorar algo linearmente, logo, o ganho de tempo com o número de threads tende a diminuir conforme aumentar as mesmas.

Ao colocar 10000 iterações, ao invés de 1000, ainda com 8 threads, observou-se que o tempo ganho se manteve próximo, agora com 4,13x de ganho do multi-thread. Enquanto o tempo de execução em si, ao aumentar as iterações em 10x, também aumentou proporcionalmente.

Ao aumentar o zoom em 10x, a imagem quebrou, ao colocar um valor mais modesto (2x mais), a imagem demorou um pouco mais para ser gerada (aproximadamente 1,5x mais), mas funcionou corretamente.

![Mandelbrot quebrado](src/MandelbrotGenerator/mandelbrot_quebrado.png)

Ao aumentar muito a posicão inicial do Y (de 0 para 10), a imagem gerada é um fundo vazio, e nesse caso, incrivelmente, o single-threaded funcionou melhor.
### Material bibliográfico

1: https://docs.oracle.com/javase/tutorial/essential/concurrency/

2: https://docs.oracle.com/javase/tutorial/java/javaOO/lambdaexpressions.html

3: https://docs.oracle.com/javase/8/docs/api/java/util/function/package-summary.html