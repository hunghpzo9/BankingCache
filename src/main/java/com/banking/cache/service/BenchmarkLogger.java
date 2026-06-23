package com.banking.cache.service;

import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
@Log4j2
public class BenchmarkLogger {


    private final Map<String, Queue<Long>> latencyMap =
            new ConcurrentHashMap<>();


    private final Path file =
            Paths.get("benchmark.csv");



    public void log(
            String source,
            String accountId,
            long latencyUs) {


        // lưu latency để tính p50 p95 p99
        latencyMap
                .computeIfAbsent(
                        source,
                        k -> new ConcurrentLinkedQueue<>()
                )
                .add(latencyUs);



        // ghi csv
        String line =
                System.currentTimeMillis()
                        + ","
                        + source
                        + ","
                        + accountId
                        + ","
                        + latencyUs
                        + "\n";
        log.info(line);

        try {

            Files.write(
                    file,
                    line.getBytes(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

        } catch(Exception e){
            e.printStackTrace();
        }

    }



    public void printReport(){

        System.out.println(
                "================================== REPORT !!! =================================="
        );


        latencyMap.forEach(
                (source, queue) -> {


                    List<Long> list =
                            new ArrayList<>(queue);


                    Collections.sort(list);



                    System.out.println(
                            "====== "
                                    + source
                                    + " ======"
                    );


                    System.out.println(
                            "count = "
                                    + list.size()
                    );


                    System.out.println(
                            "p50 = "
                                    + percentile(list,0.50)
                                    + " us"
                    );


                    System.out.println(
                            "p95 = "
                                    + percentile(list,0.95)
                                    + " us"
                    );


                    System.out.println(
                            "p99 = "
                                    + percentile(list,0.99)
                                    + " us"
                    );

                }
        );
    }




    private long percentile(
            List<Long> sorted,
            double p){


        if(sorted.isEmpty()){
            return 0;
        }


        int index =
                (int)Math.ceil(
                        p * sorted.size()
                ) - 1;


        return sorted.get(
                Math.max(index,0)
        );

    }




    public void clear(){

        latencyMap.clear();

        try {
            Files.deleteIfExists(file);
        }
        catch(Exception ignored){}

    }

}