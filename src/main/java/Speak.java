import com.android.ddmlib.Log;

public class Speak {
    public static String sayHello() {
        DebugBridge.init();
        Log.d("ssp", "sayHello");
        return "Hello World!";
    }
}
