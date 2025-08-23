
### Escuela Colombiana de Ingeniería
### Arquitecturas de Software - ARSW
## Ejercicio Introducción al paralelismo - Hilos - Caso BlackListSearch

### Respuestas Parte I

## 1. Implementación de CountThread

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

## **Parte II - Ejercicio Black List Search**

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

Pruebas de implementación:

![](img/blacklistthread.png)

Siguientes implementaciones:

![](img/balcklisttheradprincipal1.png)

![](img/balcklisttheradprincipal2.png)

**Parte II.I Para discutir la próxima clase (NO para implementar aún)**

La estrategia de paralelismo antes implementada es ineficiente en ciertos casos, pues la búsqueda se sigue realizando aún cuando los N hilos (en su conjunto) ya hayan encontrado el número mínimo de ocurrencias requeridas para reportar al servidor como malicioso. Cómo se podría modificar la implementación para minimizar el número de consultas en estos casos?, qué elemento nuevo traería esto al problema?

## **Parte III - Evaluación de Desempeño**

A partir de lo anterior, implemente la siguiente secuencia de experimentos para realizar las validación de direcciones IP dispersas (por ejemplo 202.24.34.55), tomando los tiempos de ejecución de los mismos (asegúrese de hacerlos en la misma máquina):

1. Un solo hilo.
2. Tantos hilos como núcleos de procesamiento (haga que el programa determine esto haciendo uso del [API Runtime](https://docs.oracle.com/javase/7/docs/api/java/lang/Runtime.html)).
3. Tantos hilos como el doble de núcleos de procesamiento.
4. 50 hilos.
5. 100 hilos.



#### Métricas a Observar

1. **CPU Utilization**: Porcentaje de uso por núcleo
2. **Memory Usage**: Heap usage y garbage collection
3. **Thread Count**: Número de hilos activos
4. **Execution Time**: Tiempo total de ejecución
5. **Speedup**: Mejora respecto al caso base
6. **Efficiency**: Speedup dividido por número de hilos




## **Parte IV - Ejercicio Black List Search**

### 1. Comportamiento del Speedup según la Ley de Amdahl

Según la **Ley de Amdahl**, el speedup máximo está limitado por la fracción secuencial del programa (parte que no se puede paralelizar).

#### Con pocos hilos (1, 2, 4, 8)
El tiempo baja significativamente porque se reduce el cuello de botella de la búsqueda en las listas negras.

#### Con muchos hilos (200, 500)
El desempeño empeora o se estabiliza debido a:

- **Overhead de creación de hilos**: Cada hilo consume memoria (stack ~1 MB) y requiere gestión del sistema operativo
- **Context switching**: Si hay más hilos que núcleos, el scheduler debe intercalarlos, generando cambios de contexto costosos
- **Sincronización y agregación**: La combinación final de resultados introduce una parte secuencial obligatoria
- **Cache thrashing**: Múltiples hilos compitiendo por memoria y caché producen mayor latencia

**Punto de equilibrio**: 200 hilos obtiene mejor rendimiento que 500 porque mantiene un balance entre paralelismo y overhead. Con 500 hilos, la sobrecarga anula las ganancias.

### 2. Uso de múltiples máquinas vs. múltiples hilos en una sola CPU

#### Escenario: 1 hilo en cada una de 100 máquinas distintas

- Cada hilo corre en un núcleo real y aislado
- Se elimina la sobrecarga de context switching
- La Ley de Amdahl se aprovecha mejor porque cada unidad trabaja en verdadero paralelismo
- El speedup se acerca más al ideal (limitado solo por la fracción secuencial)

#### Escenario: c hilos en 100/c máquinas con c núcleos cada una

- Si los hilos se distribuyen balanceadamente, el rendimiento mejora porque se aprovecha mejor la paralelización real
- La mejora será superior a un solo equipo, limitada por la parte secuencial y posible latencia de comunicación entre máquinas

### 3. Conclusiones

**Distribución óptima**: Usar 100 máquinas con 1 hilo cada una aplica mejor la Ley de Amdahl, eliminando cuellos de botella de sobrecarga en una sola CPU.

**Configuraciones híbridas**: Usar c hilos en 100/c máquinas también mejora el rendimiento, pero la eficiencia depende del balance entre hilos y núcleos disponibles.

#### Notas adicionales

- El mejor desempeño no se logra con 500 hilos porque el overhead supera los beneficios; 200 hilos es más eficiente
- Para problemas CPU-bound, usar tantos hilos como núcleos es mejor que usar el doble
- Amdahl se aplica mejor en escenarios distribuidos (100 máquinas × 1 hilo) y puede mejorar con configuraciones multicore balanceadas