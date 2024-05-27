import com.android.ddmlib.DdmPreferences;
import com.android.ddmlib.Log;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class LocalLogger {
    private static BufferedWriter bufferedWriter = null;
    public static void init(String fileName) {
        if (bufferedWriter == null) {
            try {
                bufferedWriter = new BufferedWriter(new FileWriter(fileName));
            } catch (IOException ignored) { }
            DdmPreferences.setLogLevel("verbose");
            Log.addLogger(new Log.ILogOutput() {
                @Override
                public void printLog(Log.LogLevel logLevel, String s, String s1) {
                    try {
                        bufferedWriter.write(s + " >>> " + s1 + "\n");
                        bufferedWriter.flush();
                    } catch (IOException ignored) {
                        System.out.println(s + " >>> " + s1);
                    }
                }

                @Override
                public void printAndPromptLog(Log.LogLevel logLevel, String s, String s1) {
                    // do nothing
                }
            });
        }
    }
    public static void close() {
        if (bufferedWriter != null) {
            try {
                bufferedWriter.close();
            } catch (IOException ignored) {
            }
        }
    }
}
