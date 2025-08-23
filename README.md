
### Escuela Colombiana de Ingeniería
### Arquitecturas de Software - ARSW
## Ejercicio Introducción al paralelismo - Hilos - Caso BlackListSearch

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
    
    if (N == 1) {
        for (int i=0; i<skds.getRegisteredServersCount() && ocurrencesCount<BLACK_LIST_ALARM_COUNT; i++){
            checkedListsCount++;
            if (skds.isInBlackListServer(i, ipaddress)){
                blackListOcurrences.add(i);
                ocurrencesCount++;
            }
        }
    } else {
        int totalServers = skds.getRegisteredServersCount();
        int serversPerThread = totalServers / N;
        int remainder = totalServers % N;
        
        BlackListThread[] threads = new BlackListThread[N];
        
        int currentStartIndex = 0;
        for (int i = 0; i < N; i++) {
            int startIndex = currentStartIndex;
            int endIndex = currentStartIndex + serversPerThread - 1;
            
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
        
        try {
            for (int i = 0; i < N; i++) {
                threads[i].join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        for (int i = 0; i < N; i++) {
            blackListOcurrences.addAll(threads[i].getBlackListOccurrences());
            ocurrencesCount += threads[i].getOccurrencesCount();
            checkedListsCount += threads[i].getCheckedListsCount();
        }
    }
    
    if (ocurrencesCount >= BLACK_LIST_ALARM_COUNT) {
        skds.reportAsNotTrustworthy(ipaddress);
    } else {
        skds.reportAsTrustworthy(ipaddress);
    }
    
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

### Respuestas Parte III

#### Implementación de Evaluación de Desempeño

Se crearon dos clases para evaluar el desempeño del sistema con diferentes configuraciones de hilos:

#### 1. PerformanceEvaluator - Evaluación Completa

```java
package edu.eci.arsw.blacklistvalidator;

public class PerformanceEvaluator {
    
    private static final String DISPERSED_IP = "202.24.34.55"; // IP con entradas dispersas
    private static final String CLEAN_IP = "212.24.24.55";     // IP no en ninguna lista
    private static final String MALICIOUS_IP = "200.24.34.55"; // IP encontrada rápidamente
    
    public static void main(String[] args) {
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("Available CPU cores: " + cores);
        
        // Configuraciones de prueba según Parte III
        int[] threadConfigurations = {
            1,              // 1. Un solo hilo
            cores,          // 2. Tantos hilos como núcleos de procesamiento
            cores * 2,      // 3. Tantos hilos como el doble de núcleos
            50,             // 4. 50 hilos
            100             // 5. 100 hilos
        };
        
        // Ejecutar pruebas para cada IP
        runPerformanceTests(DISPERSED_IP, threadConfigurations);
        runPerformanceTests(CLEAN_IP, threadConfigurations);
        runPerformanceTests(MALICIOUS_IP, threadConfigurations);
    }
}
```

#### 2. SimplePerformanceTest - Demostración Rápida

```java
package edu.eci.arsw.blacklistvalidator;

public class SimplePerformanceTest {
    public static void main(String[] args) {
        HostBlackListsValidator validator = new HostBlackListsValidator();
        int cores = Runtime.getRuntime().availableProcessors();
        
        int[] threadCounts = {1, cores, cores * 2, 50, 100};
        String[] testIPs = {"202.24.34.55", "212.24.24.55"};
        
        for (String ip : testIPs) {
            System.out.println("Testing IP: " + ip);
            long baselineTime = 0;
            
            for (int threads : threadCounts) {
                long startTime = System.currentTimeMillis();
                List<Integer> result = validator.checkHost(ip, threads);
                long endTime = System.currentTimeMillis();
                
                long executionTime = endTime - startTime;
                if (threads == 1) baselineTime = executionTime;
                
                double speedup = (double) baselineTime / executionTime;
                System.out.printf("%d threads: %d ms (%.2fx speedup)%n", 
                    threads, executionTime, speedup);
            }
        }
    }
}
```

#### Ejecución de las Pruebas

Para ejecutar las evaluaciones de desempeño:

```bash
# Compilar el proyecto
mvn compile

# Ejecutar evaluación simple
java -cp target/classes edu.eci.arsw.blacklistvalidator.SimplePerformanceTest

# Ejecutar evaluación completa
java -cp target/classes edu.eci.arsw.blacklistvalidator.PerformanceEvaluator
```

#### Monitoreo con jVisualVM

1. **Iniciar jVisualVM**: Ejecutar `jvisualvm` desde la línea de comandos
2. **Ejecutar las pruebas**: Correr cualquiera de las clases de evaluación
3. **Conectar el monitor**: Seleccionar el proceso Java en jVisualVM
4. **Observar métricas**:
   - **CPU**: Utilización por núcleo durante ejecución
   - **Memory**: Patrones de asignación y garbage collection
   - **Threads**: Número de hilos activos y estados

#### Resultados Esperados

**Patrones de Rendimiento Típicos:**

1. **1 hilo**: Tiempo base, utilización de un solo núcleo
2. **N hilos (núcleos)**: Mejor speedup, utilización óptima de CPU
3. **2N hilos**: Rendimiento similar o ligeramente peor que N
4. **50 hilos**: Overhead de context switching, menor eficiencia
5. **100 hilos**: Significativo overhead, posible degradación

**Speedup Teórico vs Real:**
- **Speedup ideal**: Lineal hasta el número de núcleos
- **Speedup real**: Limitado por overhead y partes secuenciales
- **Eficiencia**: Decrece conforme aumentan los hilos

#### Análisis por Tipo de IP

**IP Dispersa (202.24.34.55):**
- Mejor demostración de paralelización
- Búsqueda en todo el espacio de servidores
- Mayor beneficio del paralelismo

**IP Limpia (212.24.24.55):**
- Patrón similar a IP dispersa
- Búsqueda completa necesaria
- Buen caso para medir overhead

**IP Maliciosa (200.24.34.55):**
- Terminación temprana
- Beneficio limitado del paralelismo
- Domina la porción secuencial

#### Instrucciones para Monitoreo

```bash
# 1. Abrir jVisualVM en terminal separada
jvisualvm &

# 2. Ejecutar pruebas de rendimiento
java -cp target/classes edu.eci.arsw.blacklistvalidator.PerformanceEvaluator

# 3. En jVisualVM:
#    - Seleccionar el proceso Java
#    - Ir a pestaña "Monitor"
#    - Observar CPU y Memory durante ejecución
#    - Ir a pestaña "Threads" para ver hilos activos
```

#### Métricas a Observar

1. **CPU Utilization**: Porcentaje de uso por núcleo
2. **Memory Usage**: Heap usage y garbage collection
3. **Thread Count**: Número de hilos activos
4. **Execution Time**: Tiempo total de ejecución
5. **Speedup**: Mejora respecto al caso base
6. **Efficiency**: Speedup dividido por número de hilos

**Parte IV - Ejercicio Black List Search**

1. Según la [ley de Amdahls](https://www.pugetsystems.com/labs/articles/Estimating-CPU-Performance-using-Amdahls-Law-619/#WhatisAmdahlsLaw?):

	![](img/ahmdahls.png), donde _S(n)_ es el mejoramiento teórico del desempeño, _P_ la fracción paralelizable del algoritmo, y _n_ el número de hilos, a mayor _n_, mayor debería ser dicha mejora. Por qué el mejor desempeño no se logra con los 500 hilos?, cómo se compara este desempeño cuando se usan 200?. 

2. Cómo se comporta la solución usando tantos hilos de procesamiento como núcleos comparado con el resultado de usar el doble de éste?.

3. De acuerdo con lo anterior, si para este problema en lugar de 100 hilos en una sola CPU se pudiera usar 1 hilo en cada una de 100 máquinas hipotéticas, la ley de Amdahls se aplicaría mejor?. Si en lugar de esto se usaran c hilos en 100/c máquinas distribuidas (siendo c es el número de núcleos de dichas máquinas), se mejoraría?. Explique su respuesta.



