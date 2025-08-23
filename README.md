# Laboratorio: Introducción al Paralelismo - Hilos
## Caso BlackListSearch

**Estudiante:** Diego Cárdenas  
**Curso:** Arquitecturas de Software - ARSW  
**Institución:** Escuela Colombiana de Ingeniería Julio Garavito

---

## Tabla de Contenidos

1. [Parte I - CountThread](#parte-i---countthread)
2. [Parte II - BlackListSearch](#parte-ii---blacklistsearch)
3. [Parte III - Evaluación de Desempeño](#parte-iii---evaluación-de-desempeño)
4. [Parte IV - Análisis de Resultados](#parte-iv---análisis-de-resultados)
5. [Conclusiones](#conclusiones)

---

## Parte I - CountThread

### 1. Implementación de CountThread

La clase `CountThread` extiende de `Thread` y define el ciclo de vida de un hilo que imprime números en un rango específico entre A y B:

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

### 2. Implementación del método main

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

### 3. Análisis de comportamiento con start()

Al ejecutar con `start()`, la salida muestra que los números de diferentes hilos se intercalan de manera no determinística:

```
Thread Thread-0: 0
Thread Thread-1: 99
Thread Thread-0: 1
Thread Thread-2: 200
Thread Thread-1: 100
...
```

Los hilos se ejecutan de forma concurrente, por lo que el orden de impresión no es predecible.

### 4. Diferencia entre start() y run()

Al cambiar `start()` por `run()`, se observan los siguientes cambios:

**Resultado con run():**
```
Thread main: 0
Thread main: 1
Thread main: 2
...
Thread main: 299
```

#### Análisis de diferencias:

| Método | Comportamiento | Contexto de ejecución | Orden |
|--------|----------------|----------------------|--------|
| `start()` | Crea nuevos hilos de ejecución | Múltiples hilos concurrentes | No determinístico |
| `run()` | Ejecución secuencial | Hilo principal (main) | Secuencial y predecible |

**Razones del cambio:**
- **Con `start()`**: Aprovecha paralelismo real, múltiples núcleos de CPU
- **Con `run()`**: Ejecución secuencial, como invocar cualquier método normal

---

## Parte II - BlackListSearch

### 1. Implementación de BlackListThread

Se implementó la clase `BlackListThread` que extiende Thread para buscar en segmentos específicos de servidores:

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
    
    public BlackListThread(int startIndex, int endIndex, String ipAddress, 
                          HostBlacklistsDataSourceFacade skds) {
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
    
    // Métodos getter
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

### 2. Modificación del método checkHost

Se agregó una sobrecarga del método `checkHost` que acepta un parámetro N para especificar el número de hilos:

```java
public List<Integer> checkHost(String ipaddress, int N){
    
    LinkedList<Integer> blackListOcurrences = new LinkedList<>();
    int ocurrencesCount = 0;
    HostBlacklistsDataSourceFacade skds = HostBlacklistsDataSourceFacade.getInstance();
    int checkedListsCount = 0;
    
    if (N == 1) {
        // Implementación secuencial para un hilo
        for (int i=0; i<skds.getRegisteredServersCount() && ocurrencesCount<BLACK_LIST_ALARM_COUNT; i++){
            checkedListsCount++;
            if (skds.isInBlackListServer(i, ipaddress)){
                blackListOcurrences.add(i);
                ocurrencesCount++;
            }
        }
    } else {
        // Implementación paralela para N hilos
        int totalServers = skds.getRegisteredServersCount();
        int serversPerThread = totalServers / N;
        int remainder = totalServers % N;
        
        BlackListThread[] threads = new BlackListThread[N];
        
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
        
        // Sincronización: esperar a que terminen todos los hilos
        try {
            for (int i = 0; i < N; i++) {
                threads[i].join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Agregación de resultados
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

### Características de la implementación:

1. **División equitativa del trabajo**: El espacio de servidores se distribuye entre N hilos
2. **Paralelización efectiva**: Aprovechamiento de múltiples núcleos de CPU
3. **Sincronización**: Uso de `join()` para coordinar la finalización de hilos
4. **Agregación de resultados**: Combinación de resultados de todos los hilos
5. **Compatibilidad**: Mantenimiento de la interfaz original

### Evidencias de implementación:

![BlackListThread Implementation](img/blacklistthread.png)

![BlackListThread Principal 1](img/balcklisttheradprincipal1.png)

![BlackListThread Principal 2](img/balcklisttheradprincipal2.png)

### 2.1 Discusión - Optimización futura

La estrategia actual es ineficiente cuando los N hilos ya han encontrado el número mínimo de ocurrencias requeridas, pero continúan buscando. Una optimización podría implementar:

- **Early termination**: Detener todos los hilos cuando se alcance el threshold
- **Shared counter**: Variable compartida con sincronización para el conteo de ocurrencias
- **Elementos nuevos**: Sincronización adicional, posible overhead de coordinación

---

## Parte III - Evaluación de Desempeño

Se realizaron experimentos de validación con la IP `202.24.34.55`, midiendo tiempos de ejecución para diferentes configuraciones:

### Configuraciones evaluadas:

1. **1 hilo (secuencial)**
2. **16 hilos** (igual al número de núcleos del procesador)
3. **32 hilos** (doble de núcleos de procesamiento)
4. **50 hilos**
5. **100 hilos**

### Resultados experimentales:

#### 1 Hilo
![1 Thread Result](img/III_1_thread.png)

#### 16 Hilos
![16 Threads Result](img/III_16_thread.png)

#### 32 Hilos
![32 Threads Result](img/III_32_thread.png)

#### 50 Hilos
![50 Threads Result](img/III_50_thread.png)

#### 100 Hilos
![100 Threads Result](img/III_100_thread.png)

### Tabla de resultados:

| Número de Hilos | Tiempo (ms) | Speedup | Eficiencia |
|-----------------|-------------|---------|------------|
| 1               | 108,591     | 1.0     | 100%       |
| 16              | 7,756       | 14.0    | 87.5%      |
| 32              | 3,749       | 28.9    | 90.3%      |
| 50              | 2,439       | 44.5    | 89.0%      |
| 100             | 1,216       | 89.3    | 89.3%      |

### Gráfico de rendimiento:

![Performance Graph](img/grafico.png)

### Testing y validación:

![Code Testing](img/code_testing.png)

### Análisis de métricas:

- **CPU Utilization**: Mayor aprovechamiento conforme aumentan los hilos
- **Memory Usage**: Incremento lineal con el número de hilos
- **Thread Management**: Overhead creciente pero manejable hasta 100 hilos
- **Speedup**: Mejora significativa, especialmente hasta 50 hilos

---

## Parte IV - Análisis de Resultados

### 1. Comportamiento del Speedup según la Ley de Amdahl

La **Ley de Amdahl** establece que el speedup máximo está limitado por la fracción secuencial del programa:

```
Speedup = 1 / (S + (1-S)/N)
```

Donde:
- S = fracción secuencial del programa
- N = número de procesadores

#### Análisis por configuración:

**Con pocos hilos (1, 16, 32):**
- Reducción significativa del tiempo
- Aprovechamiento efectivo de múltiples núcleos
- Overhead mínimo de gestión de hilos

**Con muchos hilos (50, 100):**
- Mejoras marginales decrecientes
- Mayor overhead de creación y gestión de hilos
- Context switching más frecuente

### 2. Limitaciones observadas:

- **Overhead de hilos**: Cada hilo consume ~1MB de stack
- **Context switching**: Intercambio costoso entre hilos cuando N > núcleos
- **Sincronización**: La agregación final introduce secuencialidad obligatoria
- **Cache contention**: Competencia por recursos de memoria

### 3. Comparación: múltiples máquinas vs. múltiples hilos

#### Escenario A: 1 hilo en 100 máquinas distintas
**Ventajas:**
- Paralelismo real sin context switching
- Eliminación de overhead de sincronización local
- Mejor aprovechamiento de la Ley de Amdahl

#### Escenario B: c hilos en 100/c máquinas
**Ventajas:**
- Balance entre paralelismo y distribución
- Reduce latencia de comunicación entre máquinas
- Aprovecha mejor recursos locales

**Conclusión**: La distribución en múltiples máquinas mejora el rendimiento al eliminar la competencia por recursos locales.

---

## Conclusiones

### Principales hallazgos:

1. **Paralelismo efectivo**: La implementación con hilos redujo significativamente el tiempo de ejecución (de 108.5s a 1.2s con 100 hilos)

2. **Punto óptimo**: Existe un balance entre número de hilos y overhead; 32-50 hilos mostraron la mejor relación eficiencia/rendimiento

3. **Ley de Amdahl en práctica**: Se observaron las limitaciones teóricas del paralelismo debido a la fracción secuencial inherente

4. **Escalabilidad**: El sistema maneja eficientemente hasta 100 hilos sin degradación significativa

### Lecciones aprendidas:

- **Diseño de threads**: La importancia de una división equitativa del trabajo
- **Sincronización**: El uso apropiado de `join()` para coordinación
- **Métricas de rendimiento**: La evaluación integral considerando tiempo, speedup y eficiencia
- **Limitaciones reales**: Los factores que impiden el speedup lineal ideal