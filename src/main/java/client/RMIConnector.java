package client;

import common.HotelService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * RMIConnector
 * -----------------------------------------------------------------
 * Client Package ထဲက Servlet (AdminServlet / UserServlet) တွေက RMI
 * Server ဆီကို ဆက်သွယ်ချင်တိုင်း ဒီ Class ကနေတဆင့်ပဲ ဆက်သွယ်ပါတယ်။
 * "HotelService" ဆိုတဲ့ Registry ထဲက Object ကို ရှာပြီး (lookup) Stub
 * ကို ပြန်ပေးမှာ ဖြစ်ပါတယ်။
 *
 * Stub ကို "static" variable ထဲ တစ်ကြိမ်ရှာပြီးရင် Cache လုပ်ထားပါတယ်
 * (Request တိုင်း Registry ကို ထပ်ခါထပ်ခါ မရှာတော့ဘဲ Performance ကောင်းအောင်)။
 * RMI Server ပိတ်သွားလို့ Connection ပြတ်တောက်ရင်တော့ getHotelService()
 * ကို ခေါ်တဲ့အခါ RemoteException တက်ပြီး AdminServlet/UserServlet ဘက်က
 * ဖမ်းယူပြီး "စနစ်ခေတ္တချို့ယွင်းနေပါသည်" ဟု User ကို ပြသနိုင်ပါမယ်။
 */
public class RMIConnector {

    private static final String RMI_HOST = "localhost"; // RMIServer run ထားတဲ့ IP/Host
    private static final int RMI_PORT = 1099;            // RMIServer.java မှာ သတ်မှတ်ထားတဲ့ Port
    private static final String SERVICE_NAME = "HotelService";

    // Cache လုပ်ထားတဲ့ Stub (Singleton-like)
    private static HotelService hotelService;

    // Constructor ကို private ထားပြီး Object ဖန်တီးခွင့် ပိတ်ထားတယ် (Static Utility Class)
    private RMIConnector() {
    }

    /**
     * HotelService Stub ကို ပြန်ပေးမယ့် Method။
     * ပထမဆုံးအကြိမ် ခေါ်တဲ့အခါ Registry ကို lookup လုပ်ပြီး Cache လုပ်ထားမယ်၊
     * နောက်ပိုင်း ခေါ်တိုင်း Cache ထဲက အတိုင်း ချက်ချင်း ပြန်ပေးမယ်။
     */
    public static synchronized HotelService getHotelService() throws RemoteException {
        if (hotelService == null) {
            try {
                Registry registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);
                hotelService = (HotelService) registry.lookup(SERVICE_NAME);
            } catch (NotBoundException e) {
                throw new RemoteException(
                        "RMI Service 'HotelService' ကို ရှာမတွေ့ပါ။ RMIServer.java ကို "
                                + "Run ထားပြီးသားလား စစ်ဆေးပါ။", e);
            }
        }
        return hotelService;
    }
}