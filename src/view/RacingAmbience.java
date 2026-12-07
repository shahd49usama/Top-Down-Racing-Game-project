package view;

import java.io.InputStream;
import java.io.BufferedInputStream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import model.Bike;
import model.Truck;
import model.Vehicle;

final class RacingAmbience {
    private static final double RATE = 44100.0;
    private static final int TABLE_SIZE = 2048;
    private static final double SMOOTH = 1.0 - Math.exp(-1.0 / (RATE * .075));
    private static final double[][] WAVES = makeWaves();
    private final short[] crowd = loadClip("crowd_loop.wav");
    private final short[] commentary = loadClip("race_commentary.wav");
    private int commentaryIndex;
    private double commentaryGain;
    private final EngineVoice one = new EngineVoice(0.0);
    private final EngineVoice two = new EngineVoice(.31);
    private volatile State state = new State(0,0,0,0,0,0,false,false,false,false,false);
    private int crowdIndex;
    private double crowdGain, cheerSurge;
    private boolean wasStarted, wasFinished;

    void update(Vehicle first, Vehicle second, boolean throttle1, boolean throttle2,
                boolean started, boolean finished) {
        state = new State(speed(first), speed(second), type(first), type(second),
                first != null && first.isBoosted() ? 1 : 0,
                second != null && second.isBoosted() ? 1 : 0,
                throttle1, throttle2, started, finished, true);
    }

    void reset(Vehicle first, Vehicle second) {
        update(first, second, false, false, false, false);
    }

    // Read one immutable snapshot per block, rather than game-model data on the audio thread.
    State snapshot() { return state; }

    int nextSample(State s) {
        if ((s.started && !wasStarted) || (s.finished && !wasFinished)) cheerSurge = .16;
        if (!s.started && wasStarted) commentaryIndex = 0;
        wasStarted = s.started;
        wasFinished = s.finished;
        cheerSurge *= .99998;
        double targetCrowd = !s.active ? 0 : (s.finished ? .26 : s.started ? .17 : .20) + cheerSurge;
        crowdGain += SMOOTH * (targetCrowd - crowdGain);
        double crowdSound = 0;
        if (crowd.length > 0) {
            crowdSound = crowd[crowdIndex++] * crowdGain;
            if (crowdIndex >= crowd.length) crowdIndex = 0;
        }
        boolean enginesOn = s.active && !s.finished;
        double a = one.sample(s.speed1,s.kind1,s.throttle1 && s.started,s.boost1,enginesOn);
        double b = two.sample(s.speed2,s.kind2,s.throttle2 && s.started,s.boost2,enginesOn);
        // Fixed prerecorded broadcast, independent of race events. Pause at finish.
        boolean broadcastOn = s.active && !s.finished;
        commentaryGain += SMOOTH * ((broadcastOn ? .48 : 0) - commentaryGain);
        double voice = 0;
        if (commentary.length > 0 && (broadcastOn || commentaryGain > .001)) {
            voice = commentary[commentaryIndex++] * commentaryGain;
            if (commentaryIndex >= commentary.length) commentaryIndex = 0;
        }
        return (int)(crowdSound + a + b + voice);
    }

    private static double speed(Vehicle v) {
        return v == null ? 0 : Math.min(1.4, Math.abs(v.getSpeed()) / Math.max(1,v.getMaxSpeed()));
    }
    private static int type(Vehicle v) { return v instanceof Bike ? 1 : v instanceof Truck ? 2 : 0; }

    private static short[] loadClip(String filename) {
        try (InputStream raw = RacingAmbience.class.getResourceAsStream("/view/assets/" + filename)) {
            if (raw == null) return new short[0];
            try (AudioInputStream stream = AudioSystem.getAudioInputStream(new BufferedInputStream(raw))) {
                byte[] bytes = stream.readAllBytes();
                short[] samples = new short[bytes.length/2];
                for(int i=0;i<samples.length;i++) samples[i]=(short)((bytes[2*i]&255)|(bytes[2*i+1]<<8));
                return samples;
            }
        } catch (Exception e) { return new short[0]; }
    }

    private static double[][] makeWaves() {
        double[][] tables = new double[3][TABLE_SIZE];
        double[][] amps = {{.68,.43,.23,.22,.11,.08,.05,.04},
                           {.42,.61,.35,.24,.19,.13,.09,.05},
                           {.82,.32,.28,.13,.09,.07,.04,.03}};
        for(int kind=0;kind<3;kind++) {
            double peak=0;
            for(int i=0;i<TABLE_SIZE;i++) {
                double phase=2*Math.PI*i/TABLE_SIZE;
                double y=0;
                for(int k=0;k<amps[kind].length;k++) y+=amps[kind][k]*Math.sin((k+1)*phase + .19*k*k);
                tables[kind][i]=y; peak=Math.max(peak,Math.abs(y));
            }
            for(int i=0;i<TABLE_SIZE;i++) tables[kind][i]/=peak;
        }
        return tables;
    }

    static final class State {
        final double speed1,speed2; final int kind1,kind2,boost1,boost2;
        final boolean throttle1,throttle2,started,finished,active;
        State(double a,double b,int k1,int k2,int b1,int b2,boolean t1,boolean t2,boolean s,boolean f,boolean active) {
            speed1=a;speed2=b;kind1=k1;kind2=k2;boost1=b1;boost2=b2;throttle1=t1;throttle2=t2;started=s;finished=f;this.active=active;
        }
    }

    private static final class EngineVoice {
        private double phase, pitch=45, gain, noise, rumble, shiftDip=1;
        private int gear;
        private int seed=0x1357ace;
        EngineVoice(double offset) { phase=offset; seed+=(int)(offset*100000); }
        double sample(double speed,int kind,boolean throttle,int boost,boolean on) {
            // Audio-only virtual gear shifts; no changes to vehicle transmission or physics.
            double[] limits = kind==2 ? TRUCK_GEARS : kind==1 ? BIKE_GEARS : CAR_GEARS;
            while(gear<limits.length-1 && speed>limits[gear]) {gear++;shiftDip=.60;}
            while(gear>0 && speed<limits[gear-1]-.035) {gear--;shiftDip=.75;}
            double floor=gear==0?0:limits[gear-1];
            double rev=Math.max(0,Math.min(1.25,(speed-floor)/Math.max(.08,limits[gear]-floor)));
            double base=kind==1?88:kind==2?29:49;
            double range=kind==1?230:kind==2?74:146;
            double targetPitch=base+range*(rev*.77+(gear>0?.18:0))+(throttle?base*.22:0)+boost*12;
            pitch+=SMOOTH*(targetPitch-pitch);
            shiftDip+=SMOOTH*(1-shiftDip);
            double targetGain=on?(throttle?3800:1450)+Math.min(speed,1)*1850:0;
            gain+=SMOOTH*(targetGain-gain);
            phase+=pitch/RATE; if(phase>=1)phase-=1;
            double at=phase*TABLE_SIZE; int index=(int)at; double fraction=at-index;
            double[] wave=WAVES[kind]; double tone=wave[index]+fraction*(wave[(index+1)%TABLE_SIZE]-wave[index]);
            seed^=seed<<13; seed^=seed>>>17; seed^=seed<<5;
            double raw=seed/(double)Integer.MAX_VALUE;
            noise+=.12*(raw-noise); rumble+=.023*(raw-rumble);
            return gain*shiftDip*(.76*tone+.24*rumble+.20*noise*(throttle?1.4:.5));
        }
    }
    private static final double[] CAR_GEARS={.19,.36,.54,.75,1.05,1.50};
    private static final double[] BIKE_GEARS={.15,.31,.49,.69,.91,1.50};
    private static final double[] TRUCK_GEARS={.18,.39,.67,1.50};
}
