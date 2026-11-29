package pool.sound;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Pure Java sound synthesizer for pool audio effects.
 * Generates crisp wooden cue impacts, phenolic resin ball clicks, cushion thuds, and pocket drops.
 */
public class SoundManager {
    private static SoundManager instance;
    private final ExecutorService soundPool = Executors.newFixedThreadPool(4);
    private boolean soundEnabled = true;

    private SoundManager() {}

    public static synchronized SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public void playCueHit(double powerRatio) {
        if (!soundEnabled) return;
        soundPool.submit(() -> {
            try {
                int sampleRate = 44100;
                int durationMs = 120;
                int totalSamples = (sampleRate * durationMs) / 1000;
                byte[] buffer = new byte[totalSamples * 2];

                double power = Math.max(0.1, Math.min(1.0, powerRatio));
                double baseFreq = 180 + 80 * power;

                for (int i = 0; i < totalSamples; i++) {
                    double t = (double) i / sampleRate;
                    double env = Math.exp(-t * 35.0); // sharp decay
                    // blend low frequency pop and wood crack noise
                    double wave = Math.sin(2.0 * Math.PI * baseFreq * t);
                    double noise = (Math.random() * 2.0 - 1.0) * Math.exp(-t * 90.0);
                    double sample = (wave * 0.7 + noise * 0.3) * env * power;

                    short val = (short) (sample * 30000.0);
                    buffer[i * 2] = (byte) (val & 0xFF);
                    buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
                }
                playRawPcm(buffer, sampleRate);
            } catch (Exception ignored) {}
        });
    }

    public void playBallCollision(double intensityRatio) {
        if (!soundEnabled) return;
        soundPool.submit(() -> {
            try {
                int sampleRate = 44100;
                int durationMs = 80;
                int totalSamples = (sampleRate * durationMs) / 1000;
                byte[] buffer = new byte[totalSamples * 2];

                double intensity = Math.max(0.05, Math.min(1.0, intensityRatio));
                // High-frequency crisp click (phenolic resin)
                double freq1 = 2800.0;
                double freq2 = 4200.0;

                for (int i = 0; i < totalSamples; i++) {
                    double t = (double) i / sampleRate;
                    double env = Math.exp(-t * 60.0);
                    double sample = (0.6 * Math.sin(2 * Math.PI * freq1 * t) +
                                    0.4 * Math.sin(2 * Math.PI * freq2 * t)) * env * intensity;

                    short val = (short) (sample * 28000.0);
                    buffer[i * 2] = (byte) (val & 0xFF);
                    buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
                }
                playRawPcm(buffer, sampleRate);
            } catch (Exception ignored) {}
        });
    }

    public void playCushionBounce(double intensityRatio) {
        if (!soundEnabled) return;
        soundPool.submit(() -> {
            try {
                int sampleRate = 44100;
                int durationMs = 90;
                int totalSamples = (sampleRate * durationMs) / 1000;
                byte[] buffer = new byte[totalSamples * 2];

                double intensity = Math.max(0.1, Math.min(1.0, intensityRatio));
                double freq = 120.0; // low frequency rubber thud

                for (int i = 0; i < totalSamples; i++) {
                    double t = (double) i / sampleRate;
                    double env = Math.exp(-t * 40.0);
                    double sample = Math.sin(2 * Math.PI * freq * t) * env * intensity;

                    short val = (short) (sample * 24000.0);
                    buffer[i * 2] = (byte) (val & 0xFF);
                    buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
                }
                playRawPcm(buffer, sampleRate);
            } catch (Exception ignored) {}
        });
    }

    public void playPocketDrop() {
        if (!soundEnabled) return;
        soundPool.submit(() -> {
            try {
                int sampleRate = 44100;
                int durationMs = 180;
                int totalSamples = (sampleRate * durationMs) / 1000;
                byte[] buffer = new byte[totalSamples * 2];

                for (int i = 0; i < totalSamples; i++) {
                    double t = (double) i / sampleRate;
                    double env = Math.sin(Math.PI * t / (durationMs / 1000.0));
                    // hollow drop sound: descending frequency
                    double freq = 260.0 - 100.0 * (t * 5.0);
                    double sample = Math.sin(2 * Math.PI * freq * t) * env * 0.7;

                    short val = (short) (sample * 26000.0);
                    buffer[i * 2] = (byte) (val & 0xFF);
                    buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
                }
                playRawPcm(buffer, sampleRate);
            } catch (Exception ignored) {}
        });
    }

    private void playRawPcm(byte[] buffer, int sampleRate) {
        try {
            AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
            Clip clip = AudioSystem.getClip();
            clip.open(format, buffer, 0, buffer.length);
            clip.start();
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
        } catch (Exception ignored) {}
    }
}
