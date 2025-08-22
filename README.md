
### Escuela Colombiana de Ingeniería
### Arquitecturas de Software - ARSW
## Ejercicio Introducción al paralelismo - Hilos - Caso BlackListSearch


### Dependencias:
####   Lecturas:
*  [Threads in Java](http://beginnersbook.com/2013/03/java-threads/)  (Hasta 'Ending Threads')
*  [Threads vs Processes]( http://cs-fundamentals.com/tech-interview/java/differences-between-thread-and-process-in-java.php)

### Descripción
  Este ejercicio contiene una introducción a la programación con hilos en Java, además de la aplicación a un caso concreto.
  

**Parte I - Introducción a Hilos en Java**

1. De acuerdo con lo revisado en las lecturas, complete las clases CountThread, para que las mismas definan el ciclo de vida de un hilo que imprima por pantalla los números entre A y B.
2. Complete el método __main__ de la clase CountMainThreads para que:
	1. Cree 3 hilos de tipo CountThread, asignándole al primero el intervalo [0..99], al segundo [99..199], y al tercero [200..299].
	2. Inicie los tres hilos con 'start()'.
	3. Ejecute y revise la salida por pantalla. 
	4. Cambie el incio con 'start()' por 'run()'. Cómo cambia la salida?, por qué?.

### Respuestas Parte I

#### 1. Implementación de CountThread

La clase `CountThread` extiende de `Thread` y define el ciclo de vida de un hilo que imprime números entre A y B:

```java
package edu.eci.arsw.threads;

public class CountThread extends Thread {
    private int a;
    private int b;
    
    public CountThread(int a, int b) {
        this.a = a;
        this.b = b;
    }
    
    @Override
    public void run() {
        for (int i = a; i <= b; i++) {
            System.out.println("Thread " + Thread.currentThread().getName() + ": " + i);
        }
    }
}
```

#### 2. Implementación del método main en CountThreadsMain

```java
package edu.eci.arsw.threads;

public class CountThreadsMain {
    
    public static void main(String a[]){
        // Crear 3 hilos con intervalos específicos
        CountThread thread1 = new CountThread(0, 99);
        CountThread thread2 = new CountThread(99, 199); 
        CountThread thread3 = new CountThread(200, 299);
        
        // Iniciar los hilos con start()
        thread1.start();
        thread2.start();
        thread3.start();
    }
}
```

#### 3. Análisis de la salida con start()

Al ejecutar con `start()`, la salida muestra que los números de diferentes hilos se intercalan de manera no determinística. Por ejemplo:
```
Thread Thread-0: 0
Thread Thread-1: 99
Thread Thread-0: 1
Thread Thread-2: 200
Thread Thread-1: 100
...
```

Los hilos se ejecutan de forma concurrente, por lo que el orden de impresión no es predecible.

#### 4. Análisis del cambio de start() por run()

Al cambiar `start()` por `run()`, la salida cambia significativamente:

```java
// Cambio en main():
thread1.run();  // En lugar de start()
thread2.run();  // En lugar de start() 
thread3.run();  // En lugar de start()
```

**Resultado con run():**
```
Thread main: 0
Thread main: 1
Thread main: 2
...
Thread main: 99
Thread main: 99
Thread main: 100
...
Thread main: 199
Thread main: 200
Thread main: 201
...
Thread main: 299
```

**¿Por qué cambia la salida?**

- **Con `start()`**: Se crean nuevos hilos de ejecución. Cada hilo tiene su propio contexto de ejecución y se ejecutan de forma concurrente. El scheduler del sistema operativo decide cuándo ejecutar cada hilo, resultando en una salida intercalada.

- **Con `run()`**: No se crean nuevos hilos. El método `run()` se ejecuta secuencialmente en el hilo principal (`main`). Es como llamar cualquier método normal, por lo que la ejecución es secuencial y ordenada.

**Diferencias clave:**
1. **Concurrencia**: `start()` permite ejecución concurrente, `run()` es secuencial
2. **Creación de hilos**: `start()` crea nuevos hilos, `run()` usa el hilo actual
3. **Rendimiento**: `start()` puede aprovechar múltiples cores, `run()` usa solo un core
4. **Orden de ejecución**: `start()` es no determinístico, `run()` es predecible

**Parte II - Ejercicio Black List Search**


Para un software de vigilancia automática de seguridad informática se está desarrollando un componente encargado de validar las direcciones IP en varios miles de listas negras (de host maliciosos) conocidas, y reportar aquellas que existan en al menos cinco de dichas listas. 

Dicho componente está diseñado de acuerdo con el siguiente diagrama, donde:

- HostBlackListsDataSourceFacade es una clase que ofrec	e una 'fachada' para realizar consultas en cualquiera de las N listas negras registradas (método 'isInBlacklistServer'), y que permite también hacer un reporte a una base de datos local de cuando una dirección IP se considera peligrosa. Esta clase NO ES MODIFICABLE, pero se sabe que es 'Thread-Safe'.

- HostBlackListsValidator es una clase que ofrece el método 'checkHost', el cual, a través de la clase 'HostBlackListDataSourceFacade', valida en cada una de las listas negras un host determinado. En dicho método está considerada la política de que al encontrarse un HOST en al menos cinco listas negras, el mismo será registrado como 'no confiable', o como 'confiable' en caso contrario. Adicionalmente, retornará la lista de los números de las 'listas negras' en donde se encontró registrado el HOST.

![](img/Model.png)

Al usarse el módulo, la evidencia de que se hizo el registro como 'confiable' o 'no confiable' se dá por lo mensajes de LOGs:

INFO: HOST 205.24.34.55 Reported as trustworthy

INFO: HOST 205.24.34.55 Reported as NOT trustworthy


Al programa de prueba provisto (Main), le toma sólo algunos segundos análizar y reportar la dirección provista (200.24.34.55), ya que la misma está registrada más de cinco veces en los primeros servidores, por lo que no requiere recorrerlos todos. Sin embargo, hacer la búsqueda en casos donde NO hay reportes, o donde los mismos están dispersos en las miles de listas negras, toma bastante tiempo.

Éste, como cualquier método de búsqueda, puede verse como un problema [vergonzosamente paralelo](https://en.wikipedia.org/wiki/Embarrassingly_parallel), ya que no existen dependencias entre una partición del problema y otra.

Para 'refactorizar' este código, y hacer que explote la capacidad multi-núcleo de la CPU del equipo, realice lo siguiente:

1. Cree una clase de tipo Thread que represente el ciclo de vida de un hilo que haga la búsqueda de un segmento del conjunto de servidores disponibles. Agregue a dicha clase un método que permita 'preguntarle' a las instancias del mismo (los hilos) cuantas ocurrencias de servidores maliciosos ha encontrado o encontró.

2. Agregue al método 'checkHost' un parámetro entero N, correspondiente al número de hilos entre los que se va a realizar la búsqueda (recuerde tener en cuenta si N es par o impar!). Modifique el código de este método para que divida el espacio de búsqueda entre las N partes indicadas, y paralelice la búsqueda a través de N hilos. Haga que dicha función espere hasta que los N hilos terminen de resolver su respectivo sub-problema, agregue las ocurrencias encontradas por cada hilo a la lista que retorna el método, y entonces calcule (sumando el total de ocurrencuas encontradas por cada hilo) si el número de ocurrencias es mayor o igual a _BLACK_LIST_ALARM_COUNT_. Si se da este caso, al final se DEBE reportar el host como confiable o no confiable, y mostrar el listado con los números de las listas negras respectivas. Para lograr este comportamiento de 'espera' revise el método [join](https://docs.oracle.com/javase/tutorial/essential/concurrency/join.html) del API de concurrencia de Java. Tenga también en cuenta:

	* Dentro del método checkHost Se debe mantener el LOG que informa, antes de retornar el resultado, el número de listas negras revisadas VS. el número de listas negras total (línea 60). Se debe garantizar que dicha información sea verídica bajo el nuevo esquema de procesamiento en paralelo planteado.

	* Se sabe que el HOST 202.24.34.55 está reportado en listas negras de una forma más dispersa, y que el host 212.24.24.55 NO está en ninguna lista negra.

### Respuestas Parte II

#### 1. Implementación de BlackListThread

Se creó la clase `BlackListThread` que extiende Thread para representar el ciclo de vida de un hilo que busca en un segmento específico de servidores:

```java
package edu.eci.arsw.blacklistvalidator;

import edu.eci.arsw.spamkeywordsdatasource.HostBlacklistsDataSourceFacade;
import java.util.LinkedList;
import java.util.List;

public class BlackListThread extends Thread {
    
    private int startIndex;
    private int endIndex;
    private String ipAddress;
    private HostBlacklistsDataSourceFacade skds;
    private List<Integer> blackListOccurrences;
    private int occurrencesCount;
    private int checkedListsCount;
    
    public BlackListThread(int startIndex, int endIndex, String ipAddress, HostBlacklistsDataSourceFacade skds) {
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.ipAddress = ipAddress;
        this.skds = skds;
        this.blackListOccurrences = new LinkedList<>();
        this.occurrencesCount = 0;
        this.checkedListsCount = 0;
    }
    
    @Override
    public void run() {
        for (int i = startIndex; i <= endIndex; i++) {
            checkedListsCount++;
            
            if (skds.isInBlackListServer(i, ipAddress)) {
                blackListOccurrences.add(i);
                occurrencesCount++;
            }
        }
    }
    
    // Método para consultar las ocurrencias encontradas
    public int getOccurrencesCount() {
        return occurrencesCount;
    }
    
    public List<Integer> getBlackListOccurrences() {
        return blackListOccurrences;
    }
    
    public int getCheckedListsCount() {
        return checkedListsCount;
    }
}
```

#### 2. Modificación del método checkHost

Se agregó una sobrecarga del método `checkHost` que acepta un parámetro N para el número de hilos:

```java
public List<Integer> checkHost(String ipaddress, int N){
    
    LinkedList<Integer> blackListOcurrences = new LinkedList<>();
    int ocurrencesCount = 0;
    HostBlacklistsDataSourceFacade skds = HostBlacklistsDataSourceFacade.getInstance();
    int checkedListsCount = 0;
    
    // Si se usa un solo hilo, usar implementación secuencial original
    if (N == 1) {
        // Implementación original secuencial
        for (int i=0; i<skds.getRegisteredServersCount() && ocurrencesCount<BLACK_LIST_ALARM_COUNT; i++){
            checkedListsCount++;
            if (skds.isInBlackListServer(i, ipaddress)){
                blackListOcurrences.add(i);
                ocurrencesCount++;
            }
        }
    } else {
        // Implementación multi-hilo
        int totalServers = skds.getRegisteredServersCount();
        int serversPerThread = totalServers / N;
        int remainder = totalServers % N;
        
        BlackListThread[] threads = new BlackListThread[N];
        
        // Crear e iniciar hilos
        int currentStartIndex = 0;
        for (int i = 0; i < N; i++) {
            int startIndex = currentStartIndex;
            int endIndex = currentStartIndex + serversPerThread - 1;
            
            // Distribuir el resto entre los primeros hilos
            if (i < remainder) {
                endIndex++;
            }
            
            if (endIndex >= totalServers) {
                endIndex = totalServers - 1;
            }
            
            threads[i] = new BlackListThread(startIndex, endIndex, ipaddress, skds);
            threads[i].start();
            
            currentStartIndex = endIndex + 1;
        }
        
        // Esperar a que todos los hilos terminen usando join()
        try {
            for (int i = 0; i < N; i++) {
                threads[i].join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Agregar resultados de todos los hilos
        for (int i = 0; i < N; i++) {
            blackListOcurrences.addAll(threads[i].getBlackListOccurrences());
            ocurrencesCount += threads[i].getOccurrencesCount();
            checkedListsCount += threads[i].getCheckedListsCount();
        }
    }
    
    // Reportar como confiable o no confiable
    if (ocurrencesCount >= BLACK_LIST_ALARM_COUNT) {
        skds.reportAsNotTrustworthy(ipaddress);
    } else {
        skds.reportAsTrustworthy(ipaddress);
    }
    
    // Mantener el LOG con información verídica
    LOG.log(Level.INFO, "Checked Black Lists:{0} of {1}", 
            new Object[]{checkedListsCount, skds.getRegisteredServersCount()});
    
    return blackListOcurrences;
}
```

#### Características de la implementación:

1. **División del trabajo**: El espacio total de servidores se divide equitativamente entre N hilos, distribuyendo el resto entre los primeros hilos si N no es divisor exacto.

2. **Paralelización**: Cada hilo busca de forma independiente en su segmento asignado, aprovechando múltiples núcleos de CPU.

3. **Sincronización**: Se usa `join()` para esperar que todos los hilos completen su trabajo antes de continuar.

4. **Agregación de resultados**: Los resultados de todos los hilos se combinan para obtener el total de ocurrencias y la lista completa de listas negras donde se encontró el host.

5. **Mantenimiento de logs**: Se preserva la información del número de listas revisadas vs. total, garantizando veracidad bajo el esquema paralelo.

6. **Compatibilidad**: Se mantiene el método original `checkHost(String ipaddress)` que internamente llama a la versión con N=1 para compatibilidad hacia atrás.


**Parte II.I Para discutir la próxima clase (NO para implementar aún)**

La estrategia de paralelismo antes implementada es ineficiente en ciertos casos, pues la búsqueda se sigue realizando aún cuando los N hilos (en su conjunto) ya hayan encontrado el número mínimo de ocurrencias requeridas para reportar al servidor como malicioso. Cómo se podría modificar la implementación para minimizar el número de consultas en estos casos?, qué elemento nuevo traería esto al problema?

**Parte III - Evaluación de Desempeño**

A partir de lo anterior, implemente la siguiente secuencia de experimentos para realizar las validación de direcciones IP dispersas (por ejemplo 202.24.34.55), tomando los tiempos de ejecución de los mismos (asegúrese de hacerlos en la misma máquina):

1. Un solo hilo.
2. Tantos hilos como núcleos de procesamiento (haga que el programa determine esto haciendo uso del [API Runtime](https://docs.oracle.com/javase/7/docs/api/java/lang/Runtime.html)).
3. Tantos hilos como el doble de núcleos de procesamiento.
4. 50 hilos.
5. 100 hilos.

Al iniciar el programa ejecute el monitor jVisualVM, y a medida que corran las pruebas, revise y anote el consumo de CPU y de memoria en cada caso. ![](img/jvisualvm.png)

Con lo anterior, y con los tiempos de ejecución dados, haga una gráfica de tiempo de solución vs. número de hilos. Analice y plantee hipótesis con su compañero para las siguientes preguntas (puede tener en cuenta lo reportado por jVisualVM):

**Parte IV - Ejercicio Black List Search**

1. Según la [ley de Amdahls](https://www.pugetsystems.com/labs/articles/Estimating-CPU-Performance-using-Amdahls-Law-619/#WhatisAmdahlsLaw?):

	![](img/ahmdahls.png), donde _S(n)_ es el mejoramiento teórico del desempeño, _P_ la fracción paralelizable del algoritmo, y _n_ el número de hilos, a mayor _n_, mayor debería ser dicha mejora. Por qué el mejor desempeño no se logra con los 500 hilos?, cómo se compara este desempeño cuando se usan 200?. 

2. Cómo se comporta la solución usando tantos hilos de procesamiento como núcleos comparado con el resultado de usar el doble de éste?.

3. De acuerdo con lo anterior, si para este problema en lugar de 100 hilos en una sola CPU se pudiera usar 1 hilo en cada una de 100 máquinas hipotéticas, la ley de Amdahls se aplicaría mejor?. Si en lugar de esto se usaran c hilos en 100/c máquinas distribuidas (siendo c es el número de núcleos de dichas máquinas), se mejoraría?. Explique su respuesta.



