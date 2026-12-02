package com.nexusteam.blacklogics.builder;

import java.io.PrintStream;
import java.io.OutputStream;

import com.nexusteam.blacklogics.builder.logger.Logger;
import com.nexusteam.blacklogics.utils.FileUtil;

public class SystemLogPrinter {

    public static void start(final Logger logger) {

        FileUtil.writeFile(ApplicationLoader.applicationContext.getExternalFilesDir(null) + "/logs.txt", "");

        PrintStream ps = new PrintStream(new OutputStream() {
            private String cache;

            @Override
            public void write(int b) {
                if (cache == null) cache = "";

                if (((char) b) == '\n') {

                    logger.d("System.out", cache);
                    cache = "";
                } else {
                    cache += (char) b;
                }
            }
        });

        System.setOut(ps);
        System.setErr(ps);
    }
}