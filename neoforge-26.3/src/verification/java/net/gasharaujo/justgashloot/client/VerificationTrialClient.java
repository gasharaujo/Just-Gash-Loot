package net.gasharaujo.justgashloot.client;
import net.gasharaujo.justgashloot.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.*;
public final class VerificationTrialClient {
    private static int stage,wait,ticks;
    private static boolean distinct,duplicate,variant,keyPacket,pausePacket;
    private static void use(Minecraft mc,BlockPos pos){
        mc.gameMode.useItemOn(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),net.minecraft.core.Direction.UP,pos,false));
    }
    public static void tick(Minecraft mc){
        try {
            if(++ticks>1800)throw new AssertionError("Trial UI timeout at stage "+stage);
            if(++wait<30)return;
            if(stage==0){mc.options.guiScale().set(2);mc.resizeGui();java.nio.file.Files.deleteIfExists(java.nio.file.Path.of("trial-ui-server-results.json"));mc.player.connection.sendCommand("jglv3setup");stage=1;wait=0;}
            else if(stage==1){use(mc,VerificationTrialScene.FIRST);stage=2;wait=0;}
            else if(stage==2){distinct=TabletSelection.active.isEmpty();use(mc,VerificationTrialScene.FIRST);stage=3;wait=0;}
            else if(stage==3){duplicate=TabletSelection.active.isEmpty();use(mc,VerificationTrialScene.SECOND);stage=4;wait=0;}
            else if(stage==4){if(!TabletSelection.active.equals("justgashloot:verification/basic"))return;use(mc,VerificationTrialScene.MACHINE);stage=5;wait=0;}
            else if(stage==5){mc.player.connection.sendCommand("jglv3open");stage=6;wait=0;}
            else if(stage==6 && ClientScreens.current(mc) instanceof LootScreen screen){
                LootMenu menu=screen.getMenu();variant=menu.trial && menu.getSlot(40).mayPlace(new ItemStack(Items.TRIAL_KEY)) && !menu.getSlot(36).mayPlace(new ItemStack(Items.TRIAL_KEY));
                capture(mc,"trial-gui-empty.png");mc.gameMode.handleContainerInput(menu.containerId,41,0,net.minecraft.world.inventory.ContainerInput.QUICK_MOVE,mc.player); stage=7;wait=0;
            }
            else if(stage==7 && ClientScreens.current(mc) instanceof LootScreen screen){
                LootMenu menu=screen.getMenu();if(menu.getSlot(40).getItem().getCount()>=64 || menu.counts[0]==0)return;
                keyPacket=menu.getSlot(40).getItem().is(Items.TRIAL_KEY) && menu.getSlot(40).getItem().getCount()>0;
                capture(mc,"trial-gui-working.png");mc.gameMode.handleInventoryButtonClick(menu.containerId,0);stage=8;wait=0;
            }
            else if(stage==8 && ClientScreens.current(mc) instanceof LootScreen screen){
                if(!screen.getMenu().paused)return;pausePacket=true;mc.options.guiScale().set(3);mc.resizeGui();stage=9;wait=0;
            }
            else if(stage==9 && ClientScreens.current(mc) instanceof LootScreen screen){capture(mc,"trial-gui-paused.png");mc.gameMode.handleInventoryButtonClick(screen.getMenu().containerId,0);stage=10;wait=0;}
            else if(stage==10 && ClientScreens.current(mc) instanceof LootScreen screen){if(screen.getMenu().paused)return;mc.player.closeContainer();mc.player.setYRot(180);mc.player.setXRot(14);stage=11;wait=0;}
            else if(stage==11){capture(mc,"trial-world-states.png");mc.player.connection.sendCommand("jglv3assert");stage=12;wait=0;}
            else if(stage==12){
                var path=java.nio.file.Path.of("trial-ui-server-results.json");if(!java.nio.file.Files.exists(path))return;
                boolean server=com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(path)).getAsJsonObject().get("passed").getAsBoolean();
                boolean passed=distinct && duplicate && variant && keyPacket && pausePacket && server;
                var result=new com.google.gson.JsonObject();result.addProperty("passed",passed);result.addProperty("distinctSources",distinct);result.addProperty("duplicateSource",duplicate);
                result.addProperty("simulatorMenu",variant);result.addProperty("keyShiftClick",keyPacket);result.addProperty("pausePacket",pausePacket);result.addProperty("serverState",server);
                java.nio.file.Files.writeString(java.nio.file.Path.of("trial-ui-results.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(result));
                System.out.println("JGL_TRIAL_UI "+(passed?"PASS":"FAIL"));mc.stop();stage=13;
            }
        }catch(Throwable error){
            error.printStackTrace();try{java.nio.file.Files.writeString(java.nio.file.Path.of("trial-ui-results.json"),"{\"passed\":false,\"stage\":"+stage+"}");}catch(Exception ignored){}mc.stop();stage=13;
        }
    }
    private static void capture(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,name,VerificationClient.renderTarget(mc),1,result -> System.out.println("JGL_SCREENSHOT "+name));}
}
