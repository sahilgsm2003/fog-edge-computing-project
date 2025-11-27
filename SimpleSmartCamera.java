package org.fog.test.perfeval;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Log;
import org.cloudbus.cloudsim.Pe;
import org.cloudbus.cloudsim.Storage;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.power.PowerHost;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;
import org.cloudbus.cloudsim.sdn.overbooking.BwProvisionerOverbooking;
import org.cloudbus.cloudsim.sdn.overbooking.PeProvisionerOverbooking;
import org.fog.application.AppEdge;
import org.fog.application.AppLoop;
import org.fog.application.Application;
import org.fog.application.selectivity.FractionalSelectivity;
import org.fog.entities.Actuator;
import org.fog.entities.FogBroker;
import org.fog.entities.FogDevice;
import org.fog.entities.FogDeviceCharacteristics;
import org.fog.entities.Sensor;
import org.fog.entities.Tuple;
import org.fog.placement.Controller;
import org.fog.placement.ModuleMapping;
import org.fog.placement.ModulePlacementMapping;
import org.fog.policy.AppModuleAllocationPolicy;
import org.fog.scheduler.StreamOperatorScheduler;
import org.fog.utils.FogLinearPowerModel;
import org.fog.utils.FogUtils;
import org.fog.utils.TimeKeeper;
import org.fog.utils.distribution.DeterministicDistribution;

public class SimpleSmartCamera {
    static List<FogDevice> fogDevices = new ArrayList<FogDevice>();
    static List<Sensor> sensors = new ArrayList<Sensor>();
    static List<Actuator> actuators = new ArrayList<Actuator>();
    
    // Options: "Home_Router" (Edge)  OR  "cloud" (Cloud)
    static String WHERE_TO_RUN = "cloud"; 

    // TASK DIFFICULTY
    // Options: 2000 (Easy/Light) OR  500000 (Hard/Heavy)
    static long TASK_DIFFICULTY = 2000;
   
    static double CLOUD_DELAY = 100.0; 
    static double EDGE_DELAY  = 2.0;   
    
    // CPU Power
    static int CLOUD_MIPS = 44800; // Super Computer (Fast)
    static int EDGE_MIPS  = 2800;  // Weak Router (Slow)
    
    public static void main(String[] args) {
        try {
            Log.disable();
            
            System.out.println("=========================================");
            System.out.println("STARTING SIMULATION: Smart Security Camera");
            System.out.println("-----------------------------------------");
            System.out.println("LOCATION STRATEGY : " + WHERE_TO_RUN);
            System.out.println("TASK DIFFICULTY   : " + TASK_DIFFICULTY + " instructions");
            System.out.println("-----------------------------------------");

            int num_user = 1;
            Calendar calendar = Calendar.getInstance();
            CloudSim.init(num_user, calendar, false);
            String appId = "smart_camera_app";
            FogBroker broker = new FogBroker("broker"); //coordinates bw differnt entities, middleman bw cloud and fog.

            createHardware(broker.getId(), appId);
            Application application = createApplication(appId, broker.getId());

            ModuleMapping moduleMapping = ModuleMapping.createModuleMapping(); // to configure differnt modules to differnt devices.
            
            moduleMapping.addModuleToDevice("Motion_Detector", WHERE_TO_RUN); 
            
            Controller controller = new Controller("master-controller", fogDevices, sensors, actuators); 
            // manages the whole sim, knows all the devices and controls how the app runs.
            controller.submitApplication(application, 0, new ModulePlacementMapping(fogDevices, application, moduleMapping));

            TimeKeeper.getInstance().setSimulationStartTime(Calendar.getInstance().getTimeInMillis());
            CloudSim.startSimulation();
            CloudSim.stopSimulation();

            System.out.println("Simulation Finished.");
            System.out.println("Check results below for LOOP DELAY (Total Time) and CPU DELAY (Processing Time).");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void createHardware(int userId, String appId) {
        // 1. THE CLOUD
        FogDevice cloud = createFogDevice("cloud", CLOUD_MIPS, 40000, 100, 10000, 0, 0.01, 16*103, 16*83.25);
        cloud.setParentId(-1);
        fogDevices.add(cloud);

        // 2. THE ROUTER
        FogDevice router = createFogDevice("Home_Router", EDGE_MIPS, 4000, 10000, 10000, 1, 0.0, 107.339, 83.4333);
        router.setParentId(cloud.getId()); 
        router.setUplinkLatency(CLOUD_DELAY); // 100ms to Cloud
        fogDevices.add(router);

        // 3. THE CAMERA (SENSOR)
        Sensor camera = new Sensor("Camera", "CAMERA_FEED", userId, appId, new DeterministicDistribution(1000));
        // generate 1 packet every 1000ms
        camera.setGatewayDeviceId(router.getId());
        camera.setLatency(1.0); // 1ms to Router
        sensors.add(camera);

        // 4. THE ALARM (ACTUATOR)
        Actuator alarm = new Actuator("Alarm", userId, appId, "ALARM_SIGNAL");
        alarm.setGatewayDeviceId(router.getId());
        alarm.setLatency(1.0); // 1ms to Router
        actuators.add(alarm);
    }

    private static Application createApplication(String appId, int userId){
        Application application = Application.createApplication(appId, userId);
        
        application.addAppModule("Motion_Detector", 10);

        application.addAppEdge("CAMERA_FEED", "Motion_Detector", TASK_DIFFICULTY, 500, "CAMERA_FEED", Tuple.UP, AppEdge.SENSOR);
        // 500 bytes n/w transfer, source is sensor.
        application.addAppEdge("Motion_Detector", "ALARM_SIGNAL", 100, 500, "DETECTED", Tuple.DOWN, AppEdge.ACTUATOR);
        
        application.addTupleMapping("Motion_Detector", "CAMERA_FEED", "DETECTED", new FractionalSelectivity(1.0));
        // for every one input it generates 1 o/p
        // when detects camera feel, o/p the signal.

        final AppLoop loop1 = new AppLoop(new ArrayList<String>(){{add("CAMERA_FEED");add("Motion_Detector");add("ALARM_SIGNAL");}});
        List<AppLoop> loops = new ArrayList<AppLoop>(){{add(loop1);}};
        application.setLoops(loops);

        return application;
    }

    private static FogDevice createFogDevice(String nodeName, long mips, int ram, long upBw, long downBw, int level, double ratePerMips, double busyPower, double idlePower) {
        List<Pe> peList = new ArrayList<Pe>();
        peList.add(new Pe(0, new PeProvisionerOverbooking(mips)));
        int hostId = FogUtils.generateEntityId();
        PowerHost host = new PowerHost(hostId, new RamProvisionerSimple(ram), new BwProvisionerOverbooking(10000), 1000000, peList, new StreamOperatorScheduler(peList), new FogLinearPowerModel(busyPower, idlePower));
        List<Host> hostList = new ArrayList<Host>();
        hostList.add(host);
        FogDeviceCharacteristics characteristics = new FogDeviceCharacteristics("x86", "Linux", "Xen", host, 10.0, 3.0, 0.05, 0.001, 0.0);
        try {
            FogDevice fogdevice = new FogDevice(nodeName, characteristics, new AppModuleAllocationPolicy(hostList), new LinkedList<Storage>(), 10, upBw, downBw, 0, ratePerMips);
            fogdevice.setLevel(level);
            return fogdevice;
        } catch (Exception e) { return null; }
    }
}