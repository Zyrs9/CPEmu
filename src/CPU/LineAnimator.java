package CPU;

import java.util.ArrayList;
import javafx.application.Platform;
import javafx.scene.shape.Line;

public class LineAnimator extends Thread{
    private ArrayList<Line> bus;
    private Boolean setReverse;
    
    public void setBusAndSence(ArrayList<Line> bus, Boolean setReverse){
        this.bus = bus;
        this.setReverse = setReverse;
    }
    
    @Override
    public void run() {
        if (this.bus == null || this.bus.isEmpty()) {
            return;
        }
        int stepDelay = Math.max(1, CPU.delay / this.bus.size());
        if(!setReverse){
            for(Line l : this.bus){
                try{
                    sleep(stepDelay);
                    Platform.runLater(() -> l.setStyle("-fx-stroke: #ff9f00;"));
                }catch(Exception ex){
                }
            }
        }else{
            for(int i = this.bus.size()-1; i >= 0; i--){
                Line l = this.bus.get(i);
                try{
                    sleep(stepDelay);
                    Platform.runLater(() -> l.setStyle("-fx-stroke: #ff9f00;"));
                }catch(Exception ex){
                }
            }
        }
    }
}
