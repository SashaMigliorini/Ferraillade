package music;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;

/**
 * Classe qui gère la musique de fond du jeu
 */
public class PlayerMusic {
    public PlayerMusic() {
        String filepath = "/res/music/Borderlands 2 (UST) - Main Menu Theme.wav";
        PlayMusic(filepath);
    }

    /**
     * Charge et lance la lecture en boucle d'un fichier audio
     * @param filepath le chemin absolu de la ressource .wav dans le classpath
     */
    private void PlayMusic(String filepath) {
        try
        {
            // URL plutôt qu'InputStream : getAudioInputStream exige un flux supportant mark/reset
            URL musicPath = PlayerMusic.class.getResource(filepath);
            if (musicPath != null)
            {
                AudioInputStream audioInput = AudioSystem.getAudioInputStream(musicPath);
                Clip clip = AudioSystem.getClip();
                clip.open (audioInput);
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }
            else
            {
                System.out.println("Can't find file");
            }
        }
        catch (Exception e)
        {
            System.out.println(e);
        }
    }
}
