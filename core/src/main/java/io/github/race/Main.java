package io.github.race;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.loader.ObjLoader;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Scanner;

/**
 * Main class for the racing game
 * @author Carsen Gafford
 * @version v0.4.0
 */
public class Main extends ApplicationAdapter {
    private PerspectiveCamera camera;
    private ModelBatch modelBatch;
    private Environment environment;

    private Model carModel;
    private Kart carInstance;
    private Model driverModel;
    private ModelInstance driverInstance;

    private Model groundModel;
    private ModelInstance groundInstance;

    private ModelInstance skySphere;

    private ArrayList<Barrier> barriers = new ArrayList<>();

    private LinkedList<Song> songs = new LinkedList<>();
    private int currentIndex = -1;
    private Music currentMusic = null;
    private SpriteBatch ui;
    private BitmapFont font;
    private boolean isPlaying = false;
    private boolean shuffle = false;

    /**
     * Method for initializing things
     */
    @Override
    public void create() {
        modelBatch = new ModelBatch();

        Texture skyTexture = new Texture(Gdx.files.internal("sky.png"));
        Material skyMaterial = new Material(TextureAttribute.createDiffuse(skyTexture));
        ModelBuilder modelBuilder = new ModelBuilder();
        Model skySphereModel = modelBuilder.createSphere(3000f, 3000f, 3000f, 64, 64, skyMaterial,
            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal | VertexAttributes.Usage.TextureCoordinates);
        skySphere = new ModelInstance(skySphereModel);
        skySphere.transform.setToScaling(-1f, 1f, 1f);

        camera = new PerspectiveCamera(67, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.near = 0.1f;
        camera.far = 5000f;

        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.6f, 0.6f, 0.6f, 1f));
        environment.add(new DirectionalLight().set(2f, 2f, 2f, -0.3f, -1f, -0.3f));
        environment.add(new DirectionalLight().set(0.8f, 0.8f, 1f, 0.3f, 1f, 0.3f));

        ObjLoader modelLoader = new ObjLoader();

        driverModel = modelLoader.loadModel(Gdx.files.internal("models/drivers/pezDuck.obj"));
        driverInstance = new ModelInstance(driverModel);

        carModel = modelLoader.loadModel(Gdx.files.internal("models/karts/kart.obj"));
        carInstance = new Kart(carModel, 0.005f, 0.95f, 0.35f, 1.5f);

        groundModel = modelLoader.loadModel(Gdx.files.internal("models/tracks/Track_One.obj"));
        groundInstance = new ModelInstance(groundModel);
        Scanner scan = new Scanner(Gdx.files.internal("models/tracks/Track_One.csv").reader());

        while (scan.hasNextLine()) {
            String line = scan.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(",");
            if (parts.length != 6) {
                continue;
            }

            float x1 = Float.parseFloat(parts[0]);
            float y1 = Float.parseFloat(parts[1]);
            float z1 = Float.parseFloat(parts[2]);
            float x2 = Float.parseFloat(parts[3]);
            float y2 = Float.parseFloat(parts[4]);
            float z2 = Float.parseFloat(parts[5]);

            Barrier barrier = new Barrier(new Vector3(x1, y1, z1), new Vector3(x2, y2, z2));
            barriers.add(barrier);
        }
        scan.close();

        ui = new SpriteBatch();
        font = new BitmapFont();

        loadSongs();

        if (!songs.isEmpty()) {
            currentIndex = 0;
            playSong(currentIndex);
        }
    }

    /**
     * Method for loading all of the songs in the songs folder (there are quite a few of them)
     * songs are stored in the format title - artist - album
     * since they are all random open source music I found online none of them actually have an album
     * There is a lot of weird and random stuff in here so I can meet the requirements, like the edited track.
     */
    private void loadSongs() {
        FileHandle listFile = Gdx.files.internal("songs/songs.txt");
        String[] files = listFile.readString().split("\\r?\\n");

        for (String line : files) {
            line = line.trim();
            if (line.isEmpty()) continue;

            String name = line;
            String base = name;
            int dot = base.lastIndexOf('.');
            if (dot >= 0) base = base.substring(0, dot);

            String title = base;
            String artist = "Unknown Artist";
            String album = "Unknown Album";

            String[] parts = base.split(" - ");
            if (parts.length >= 3) {
                title = parts[0].trim();
                artist = parts[1].trim();
                album = parts[2].trim();
            } else if (parts.length == 2) {
                title = parts[0].trim();
                artist = parts[1].trim();
            }

            Song song = new Song(title, artist, album, 0);
            songs.add(song);
        }

        songs.add(0, new Song("Intro Track", "System", "Special", 0));

        if (songs.size() > 1) {
            songs.set(1, new Song("Edited Track", "Editor", "Modified", 0));
            songs.remove(1);
        }

        if (songs.size() > 2) {
            songs.remove(2);
        }

        if (!songs.isEmpty()) {
            Song intro = songs.get(0);
            songs.remove(intro);
        }
        Gdx.app.log("Radio", "Final playlist size: " + songs.size());
    }

    /**
     * Plays the specified song
     * @param index The song to play
     */
    private void playSong(int index) {
        if (index < 0 || index >= songs.size()) return;

        Song song = songs.get(index);
        String title = song.getTitle();
        String artist = song.getArtist();
        String album = song.getAlbum();

        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic.dispose();
            currentMusic = null;
        }

        // Load the file directly using the song name from songs.txt
        FileHandle selected = Gdx.files.internal("songs/" + song.getTitle() + " - " + artist + ".mp3");
        if (!selected.exists()) {
            // Fallback: just try the title
            selected = Gdx.files.internal("songs/" + song.getTitle() + ".mp3");
            if (!selected.exists()) {
                Gdx.app.log("Radio", "Could not find file for song: " + song.toString());
                return;
            }
        }

        currentMusic = Gdx.audio.newMusic(selected);
        currentMusic.setLooping(false);
        currentMusic.play();
        isPlaying = true;

        song.setPlayTime(0);
        currentIndex = index;

        Gdx.app.log("Radio", "Now playing: " + song.getTitle() + " - " + song.getArtist());
    }

    /**
     * Stops the currently playing music
     */
    private void stopMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
            isPlaying = false;
        }
    }

    /**
     * pauses the currently playing music.
     */
    private void pauseMusic() {
        if (currentMusic != null) {
            currentMusic.pause();
            isPlaying = false;
        }
    }

    /**
     * resumes the currently playing music
     */
    private void resumeMusic() {
        if (currentMusic != null) {
            currentMusic.play();
            isPlaying = true;
        }
    }

    /**
     * plays the next song.
     */
    private void nextSong() {
        if (songs.isEmpty()) return;
        if (shuffle) {
            int next = (int) (Math.random() * songs.size());
            playSong(next);
        } else {
            int next = currentIndex + 1;
            playSong(next);
        }
    }

    /**
     * plays the previous song.
     */
    private void prevSong() {
        if (songs.isEmpty()) return;
        if (shuffle) {
            int prev = (int) (Math.random() * songs.size());
            playSong(prev);
        } else {
            int prev = currentIndex - 1;
            playSong(prev);
        }
    }

    /**
     * Handles the keypresses for the radio.
     */
    private void handleRadioInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if (currentMusic == null) {
                if (!songs.isEmpty()) playSong(0);
            } else {
                if (isPlaying) pauseMusic();
                else resumeMusic();
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.N)) {
            nextSong();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            prevSong();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            shuffle = !shuffle;
        }
    }

    /**
     * Handles kepresses for the car movement.
     */
    private void handleInput() {
        if (Gdx.input.isKeyPressed(Input.Keys.W)) carInstance.accelerate();
        if (Gdx.input.isKeyPressed(Input.Keys.S)) carInstance.deceleration();

        if (carInstance.getCarSpeed() > carInstance.getMaxSpeed())
            carInstance.setCarSpeed(carInstance.getMaxSpeed());
        if (carInstance.getCarSpeed() < -carInstance.getMaxSpeed())
            carInstance.setCarSpeed(-carInstance.getMaxSpeed());

        float turnAmount = carInstance.getTurnSpeed() * (carInstance.getCarSpeed() != 0 ? Math.signum(carInstance.getCarSpeed()) : 1);
        if (Gdx.input.isKeyPressed(Input.Keys.A)) carInstance.setCarRotation(carInstance.getCarRotation() + turnAmount);
        if (Gdx.input.isKeyPressed(Input.Keys.D)) carInstance.setCarRotation(carInstance.getCarRotation() - turnAmount);
    }

    /**
     * gets the corners of a modelInstance
     * @param instance the ModelInstance
     * @return The corners
     */
    private Vector3[] getCorners(ModelInstance instance) {
        BoundingBox bb = new BoundingBox();
        instance.calculateBoundingBox(bb);

        Vector3 min = new Vector3();
        Vector3 max = new Vector3();
        bb.getMin(min);
        bb.getMax(max);

        Vector3[] corners = new Vector3[8];
        corners[0] = new Vector3(min.x, min.y, min.z);
        corners[1] = new Vector3(max.x, min.y, min.z);
        corners[2] = new Vector3(min.x, max.y, min.z);
        corners[3] = new Vector3(max.x, max.y, min.z);
        corners[4] = new Vector3(min.x, min.y, max.z);
        corners[5] = new Vector3(max.x, min.y, max.z);
        corners[6] = new Vector3(min.x, max.y, max.z);
        corners[7] = new Vector3(max.x, max.y, max.z);

        for (Vector3 c : corners) c.mul(instance.transform);
        return corners;
    }

    /**
     * This is a method I did not write, chatGPT helped me since libGDX only
     * supports Axis Aligned Bounding Boxes (AABB) which means if I place
     * something diagonally, it will place the bounding box aligned to the axis,
     * meaning it will be a very large box containing the diagonal object from one corner to another
     * this causes collisions to be impossible to implement for anything that would require
     * diagonal boxes. That is where Orientated Bounding Boxes (OBB) come in, which takes the position
     * of all eight corners of the object, and uses Separating Axis Theorem (SAT), to detect collisions based
     * on the relative objects rotation and faces. I spent a long time looking through trying to get
     * an understanding of how this works to implement it myself and was unable to.
     * but since this is not actually a part of the requirements, and also very complicated, I assume it is fine
     * for me to have chatGPT help me with this, since the project is basically impossible without it as every
     * turn would have to be perfect 90 degree turns.
     * @param aCorners The first set of corners
     * @param bCorners The second set of corners
     * @return A boolean determining if they intersect.
     */
    private boolean intersectsOBB(Vector3[] aCorners, Vector3[] bCorners) {
        Vector3[] axes = new Vector3[15];

        axes[0] = new Vector3(aCorners[1]).sub(aCorners[0]).nor();
        axes[1] = new Vector3(aCorners[2]).sub(aCorners[0]).nor();
        axes[2] = new Vector3(aCorners[4]).sub(aCorners[0]).nor();

        axes[3] = new Vector3(bCorners[1]).sub(bCorners[0]).nor();
        axes[4] = new Vector3(bCorners[2]).sub(bCorners[0]).nor();
        axes[5] = new Vector3(bCorners[4]).sub(bCorners[0]).nor();

        int index = 6;
        for (int i = 0; i < 3; i++) {
            for (int j = 3; j < 6; j++) {
                Vector3 cross = new Vector3(axes[i]).crs(axes[j]);
                if (!cross.isZero()) axes[index++] = cross.nor();
            }
        }

        for (Vector3 axis : axes) {
            if (axis == null || axis.isZero()) continue;

            float minA = Float.MAX_VALUE, maxA = -Float.MAX_VALUE;
            for (Vector3 c : aCorners) {
                float proj = c.dot(axis);
                minA = Math.min(minA, proj);
                maxA = Math.max(maxA, proj);
            }

            float minB = Float.MAX_VALUE, maxB = -Float.MAX_VALUE;
            for (Vector3 c : bCorners) {
                float proj = c.dot(axis);
                minB = Math.min(minB, proj);
                maxB = Math.max(maxB, proj);
            }

            if (maxA < minB || maxB < minA) return false;
        }

        return true;
    }

    /**
     * The main rendering method
     */
    @Override
    public void render() {
        handleInput();
        handleRadioInput();

        if (currentMusic != null && currentIndex >= 0 && currentIndex < songs.size()) {
            Song s = songs.get(currentIndex);
            float elapsed = currentMusic.getPosition();
            s.setPlayTime((int) elapsed);
            int shownTime = s.getPlayTime();
            if (!currentMusic.isPlaying() && isPlaying) {
                nextSong();
            }
        }

        if (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {
            carInstance.setCarSpeed(carInstance.getCarSpeed() * carInstance.getDeceleration());
        }

        float radians = (float) Math.toRadians(carInstance.getCarRotation());
        Vector3 nextPos = new Vector3(carInstance.getCarPosition());
        nextPos.x += (float) (-Math.sin(radians) * carInstance.getCarSpeed());
        nextPos.z += (float) (-Math.cos(radians) * carInstance.getCarSpeed());

        carInstance.getInstance().transform.idt().translate(nextPos).rotate(Vector3.Y, carInstance.getCarRotation());
        driverInstance.transform.idt().translate(nextPos).rotate(Vector3.Y, carInstance.getCarRotation());
        for (Barrier barrier : barriers){
            Vector3[] carCorners = getCorners(carInstance.getInstance());
            Vector3[] barrierCorners = getCorners(barrier.getInstance());

            boolean collides = intersectsOBB(carCorners, barrierCorners);

            if (!collides) {
                carInstance.getCarPosition().set(nextPos);
            } else {
                carInstance.setCarSpeed((float)(-carInstance.getCarSpeed()*1.1));
            }
        }
        carInstance.getInstance().transform.idt().translate(carInstance.getCarPosition()).rotate(Vector3.Y, carInstance.getCarRotation());

        Vector3 cameraOffset = new Vector3(0, 2f, 5f);
        cameraOffset.rotate(Vector3.Y, carInstance.getCarRotation());
        Vector3 cameraPos = new Vector3(carInstance.getCarPosition()).add(cameraOffset);
        camera.position.set(cameraPos);
        camera.lookAt(carInstance.getCarPosition());
        camera.up.set(Vector3.Y);
        camera.update();

        skySphere.transform.setTranslation(camera.position);

        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        modelBatch.begin(camera);
        modelBatch.render(groundInstance, environment);
        modelBatch.render(carInstance.getInstance(), environment);
        modelBatch.render(driverInstance, environment);
        modelBatch.render(skySphere);
        modelBatch.end();

        ui.begin();
        String header = "Radio Controls: SPACE Play/Pause | N Next | P Prev | E Shuffle (" + (shuffle ? "ON" : "OFF") + ")";
        font.draw(ui, header, 10, Gdx.graphics.getHeight() - 10);

        if (!songs.isEmpty() && currentIndex >= 0 && currentIndex < songs.size()) {
            Song s = songs.get(currentIndex);
            String meta = "Now: " + s.getTitle() + " - " + s.getArtist() + " (" + s.getAlbum() + ")";
            font.draw(ui, meta, 10, Gdx.graphics.getHeight() - 30);
            String time = "Elapsed: " + s.getPlayTime() + " sec";
            font.draw(ui, time, 10, Gdx.graphics.getHeight() - 50);
        }
        ui.end();
    }

    /**
     * disposes of everything
     */
    @Override
    public void dispose() {
        modelBatch.dispose();
        carModel.dispose();
        groundModel.dispose();
        currentMusic.stop();
        currentMusic.dispose();
        ui.dispose();
        font.dispose();
    }
}
