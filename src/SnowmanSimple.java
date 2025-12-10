import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.util.gl2.GLUT;
import com.jogamp.opengl.GL;
import static com.jogamp.opengl.GL.GL_DEPTH_TEST;
import static com.jogamp.opengl.GL.GL_LEQUAL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.GLEventListener;

import com.jogamp.opengl.awt.GLJPanel;
import static com.jogamp.opengl.fixedfunc.GLLightingFunc.GL_SMOOTH;
import static com.jogamp.opengl.fixedfunc.GLMatrixFunc.GL_MODELVIEW;
import static com.jogamp.opengl.fixedfunc.GLMatrixFunc.GL_PROJECTION;
import com.jogamp.opengl.util.FPSAnimator;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

class SnowmanSimple extends GLJPanel implements GLEventListener, KeyListener {

    private static String TITLE = "Muñeco de Nieve 3D"; 
    private static final int CANVAS_WIDTH = 800;  
    private static final int CANVAS_HEIGHT = 600; 
    private static final int FPS = 60; 

    // Variables del muñeco
    float snowmanRotY = 0.0f;  // Rotación para animación automática
    
    // Variables de animación de brazos
    float armAngle = 0.0f;
    float armSwingSpeed = 1.5f;
    boolean armMovingUp = true;
    
    // Variables de control de cámara
    float camX = 0.0f;
    float camY = 2.0f;
    float camZ = 8.0f;
    float camSpeed = 0.5f;

    // Variables de luz
    float lightX = 5f;
    float lightY = 5f;
    float lightZ = 5f;
    float lightSpeed = 0.5f;

    // Material y luces.
    final float ambient[] = {0.2f, 0.2f, 0.2f, 1.0f};
    final float position[] = {lightX, lightY, lightZ, 1.0f};

    // Colores
    final float[] colorBlack = {0.0f, 0.0f, 0.0f, 1.0f};
    final float[] colorWhite = {1.0f, 1.0f, 1.0f, 1.0f};
    final float[] colorGray = {0.4f, 0.4f, 0.4f, 1.0f};
    final float[] colorDarkGray = {0.2f, 0.2f, 0.2f, 1.0f};
    final float[] colorRed = {1.0f, 0.0f, 0.0f, 1.0f};
    final float[] colorOrange = {1.0f, 0.5f, 0.0f, 1.0f};
    final float[] colorGreen = {0.0f, 0.5f, 0.0f, 1.0f};
    final float[] colorBlue = {0.0f, 0.0f, 0.8f, 1.0f};
    final float[] colorYellow = {1.0f, 1.0f, 0.0f, 1.0f};
    final float[] colorBrown = {0.4f, 0.2f, 0.0f, 1.0f};
    final float[] colorCoal = {0.1f, 0.1f, 0.1f, 1.0f};
    final float[] colorSnow = {0.95f, 0.95f, 1.0f, 1.0f};

    // Materiales
    final float mat_shininess[] = {30.0f};
    private float aspect;

    ///////////////// Funciones /////////////////////////
    public SnowmanSimple() {
        this.addGLEventListener(this);
        this.addKeyListener(this);
        this.setFocusable(true);
        this.requestFocusInWindow();
    }

    /////////////// Define Luz y Material /////////
    private GLU glu;  // para las herramientas GL 
    private GLUT glut;

    @Override
    public void init(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        
        // Configuración inicial
        gl.glClearColor(0.5f, 0.7f, 1.0f, 1.0f); // color de fondo azul cielo
        gl.glClearDepth(1.0f);
        gl.glEnable(GL_DEPTH_TEST);
        gl.glDepthFunc(GL_LEQUAL);
        gl.glEnable(GL2.GL_NORMALIZE);

        // Configuración de iluminación
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glLightModelfv(GL2.GL_LIGHT_MODEL_AMBIENT, this.ambient, 0);
        gl.glShadeModel(GL_SMOOTH);

        // Luz principal (luz 0)
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_AMBIENT, ambient, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_DIFFUSE, colorWhite, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_SPECULAR, colorWhite, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, position, 0);
        gl.glEnable(GL2.GL_LIGHT0);

        glu = new GLU();
        glut = new GLUT();
    }

    /////////////// Materiales personalizados /////////////////////
    public void setSnowMaterial(GL2 gl, int face) {
        gl.glMaterialfv(face, GL2.GL_AMBIENT, colorSnow, 0);
        gl.glMaterialfv(face, GL2.GL_DIFFUSE, colorSnow, 0);
        gl.glMaterialfv(face, GL2.GL_SPECULAR, colorWhite, 0);
        gl.glMaterialfv(face, GL2.GL_SHININESS, mat_shininess, 0);
        gl.glMaterialfv(face, GL2.GL_EMISSION, colorBlack, 0);
    }

    public void setCoalMaterial(GL2 gl, int face) {
        gl.glMaterialfv(face, GL2.GL_AMBIENT, colorCoal, 0);
        gl.glMaterialfv(face, GL2.GL_DIFFUSE, colorCoal, 0);
        gl.glMaterialfv(face, GL2.GL_SPECULAR, colorDarkGray, 0);
        gl.glMateriali(face, GL2.GL_SHININESS, 5);
        gl.glMaterialfv(face, GL2.GL_EMISSION, colorBlack, 0);
    }

    public void setCarrotMaterial(GL2 gl, int face) {
        gl.glMaterialfv(face, GL2.GL_AMBIENT, colorOrange, 0);
        gl.glMaterialfv(face, GL2.GL_DIFFUSE, colorOrange, 0);
        gl.glMaterialfv(face, GL2.GL_SPECULAR, colorYellow, 0);
        gl.glMateriali(face, GL2.GL_SHININESS, 30);
        gl.glMaterialfv(face, GL2.GL_EMISSION, colorBlack, 0);
    }

    public void setHatMaterial(GL2 gl, int face) {
        gl.glMaterialfv(face, GL2.GL_AMBIENT, colorBlack, 0);
        gl.glMaterialfv(face, GL2.GL_DIFFUSE, colorBlack, 0);
        gl.glMaterialfv(face, GL2.GL_SPECULAR, colorGray, 0);
        gl.glMateriali(face, GL2.GL_SHININESS, 50);
        gl.glMaterialfv(face, GL2.GL_EMISSION, colorBlack, 0);
    }
    public void setScarfMaterial(GL2 gl, int face) {
        gl.glMaterialfv(face, GL2.GL_AMBIENT, colorRed, 0);
        gl.glMaterialfv(face, GL2.GL_DIFFUSE, colorRed, 0);
        gl.glMaterialfv(face, GL2.GL_SPECULAR, colorWhite, 0);
        gl.glMateriali(face, GL2.GL_SHININESS, 10);
        gl.glMaterialfv(face, GL2.GL_EMISSION, colorBlack, 0);
    }
    
    public void setArmMaterial(GL2 gl, int face) {
        gl.glMaterialfv(face, GL2.GL_AMBIENT, colorBrown, 0);
        gl.glMaterialfv(face, GL2.GL_DIFFUSE, colorBrown, 0);
        gl.glMaterialfv(face, GL2.GL_SPECULAR, colorBrown, 0);
        gl.glMateriali(face, GL2.GL_SHININESS, 5);
        gl.glMaterialfv(face, GL2.GL_EMISSION, colorBlack, 0);
    }

    public void setGroundMaterial(GL2 gl, int face) {
        gl.glMaterialfv(face, GL2.GL_AMBIENT, colorWhite, 0);
        gl.glMaterialfv(face, GL2.GL_DIFFUSE, colorWhite, 0);
        gl.glMaterialfv(face, GL2.GL_SPECULAR, colorWhite, 0);
        gl.glMateriali(face, GL2.GL_SHININESS, 100);
        gl.glMaterialfv(face, GL2.GL_EMISSION, colorBlack, 0);
    }

    /////////////// Dibujar componentes del muñeco /////////////////////
    public void drawSnowball(GL2 gl, GLUT glut, float size) {
        setSnowMaterial(gl, GL.GL_FRONT_AND_BACK);
        glut.glutSolidSphere(size, 30, 30);
    }

    public void drawEyes(GL2 gl, GLUT glut) {
        setCoalMaterial(gl, GL.GL_FRONT_AND_BACK);
        
        // Ojo izquierdo
        gl.glPushMatrix();
        gl.glTranslatef(-0.15f, 0.1f, 0.5f);
        glut.glutSolidSphere(0.05f, 10, 10);
        gl.glPopMatrix();
        
        // Ojo derecho
        gl.glPushMatrix();
        gl.glTranslatef(0.15f, 0.1f, 0.5f);
        glut.glutSolidSphere(0.05f, 10, 10);
        gl.glPopMatrix();
        
        // Boca (5 puntos de carbón)
        for (int i = 0; i < 5; i++) {
            gl.glPushMatrix();
            float x = -0.1f + i * 0.05f;
            gl.glTranslatef(x, -0.1f, 0.5f);
            glut.glutSolidSphere(0.03f, 8, 8);
            gl.glPopMatrix();
        }
    }

    public void drawNose(GL2 gl, GLUT glut) {
        setCarrotMaterial(gl, GL.GL_FRONT_AND_BACK);
        
        gl.glPushMatrix();
        gl.glTranslatef(0.0f, 0.0f, 0.5f);
        gl.glRotatef(-45.0f, 1.0f, 0.0f, 0.0f); 
        glut.glutSolidCone(0.04f, 0.3f, 10, 10);
        gl.glPopMatrix();
    }

    public void drawHat(GL2 gl, GLUT glut) {
        setHatMaterial(gl, GL.GL_FRONT_AND_BACK);

        gl.glPushMatrix();
        gl.glTranslatef(0.0f, 1.35f, 0.0f);
        glut.glutSolidSphere(0.25f, 20, 20);
        gl.glPopMatrix();
    }
    public void drawScarf(GL2 gl, GLUT glut) {
        setScarfMaterial(gl, GL.GL_FRONT_AND_BACK);
        
        // Parte principal de la bufanda
        gl.glPushMatrix();
        gl.glTranslatef(0.0f, 0.2f, 0.0f);
        glut.glutSolidTorus(0.05f, 0.35f, 10, 20);
        gl.glPopMatrix();
        
        // Cola de la bufanda
        gl.glPushMatrix();
        gl.glTranslatef(0.0f, 0.2f, 0.20f);
        glut.glutSolidCube(0.7f);
        gl.glPopMatrix();
    }

    public void drawArms(GL2 gl, GLUT glut) {
        setArmMaterial(gl, GL.GL_FRONT_AND_BACK);
        
        // Brazo izquierdo 
        gl.glPushMatrix();
        gl.glTranslatef(-0.6f, 0.3f, 0.0f);
        gl.glRotatef(armAngle, 0.0f, 0.0f, 1.0f);
        gl.glRotatef(135.0f, 0.0f, 1.0f, 0.0f); 
        
        // Brazo
        gl.glPushMatrix();
        gl.glScalef(0.05f, 0.05f, 0.5f);
        glut.glutSolidCube(1.0f);
        gl.glPopMatrix();
        
        // Mano
        gl.glPushMatrix();
        gl.glTranslatef(0.0f, 0.0f, 0.25f);
        glut.glutSolidSphere(0.06f, 10, 10);
        gl.glPopMatrix();
        
        gl.glPopMatrix();
        
        // Brazo derecho 
        gl.glPushMatrix();
        gl.glTranslatef(0.6f, 0.3f, 0.0f);
        gl.glRotatef(-armAngle, 0.0f, 0.0f, 1.0f);
        gl.glRotatef(-135.0f, 0.0f, 1.0f, 0.0f); 
        
        // Brazo
        gl.glPushMatrix();
        gl.glScalef(0.05f, 0.05f, 0.5f);
        glut.glutSolidCube(1.0f);
        gl.glPopMatrix();
        
        // Mano
        gl.glPushMatrix();
        gl.glTranslatef(0.0f, 0.0f, 0.25f);
        glut.glutSolidSphere(0.06f, 10, 10);
        gl.glPopMatrix();
        
        gl.glPopMatrix();
    }

    public void drawGround(GL2 gl, GLUT glut) {
        setGroundMaterial(gl, GL.GL_FRONT_AND_BACK);
        
        gl.glPushMatrix();
        gl.glTranslatef(0.0f, -2.5f, 0.0f);
        gl.glScalef(10.0f, 0.1f, 10.0f);
        glut.glutSolidCube(1.0f);
        gl.glPopMatrix();
    }

    public void drawSnowman(GL2 gl, GLUT glut) {
        // Cuerpo (tres bolas de nieve)
        gl.glPushMatrix();
        
        // Rotación automática del muñeco
        gl.glRotatef(snowmanRotY, 0.0f, 1.0f, 0.0f);
        
        // Bola inferior (más grande)
        gl.glPushMatrix();
        gl.glTranslatef(0.0f, -1.0f, 0.0f);
        drawSnowball(gl, glut, 0.8f);
        gl.glPopMatrix();
        
        // Bola media
        gl.glPushMatrix();
        gl.glTranslatef(0.0f, 0.0f, 0.0f);
        drawSnowball(gl, glut, 0.6f);
        gl.glPopMatrix();
        
        // Bola superior
        gl.glPushMatrix();
        gl.glTranslatef(0.0f, 1.0f, 0.0f);
        drawSnowball(gl, glut, 0.5f);
        
        // Características de la cara
        drawEyes(gl, glut);
        drawNose(gl, glut);
        
        gl.glPopMatrix();
        
        // Accesorios 
        drawHat(gl, glut);
        drawScarf(gl, glut);
        drawArms(gl, glut);
        
        gl.glPopMatrix();
    }

    /////////////// Animar ////////////////////////////
    public void animate() {
        // Animar los brazos (balanceo)
        if (armMovingUp) {
            armAngle += armSwingSpeed;
            if (armAngle > 20.0f) {
                armMovingUp = false;
            }
        } else {
            armAngle -= armSwingSpeed;
            if (armAngle < -20.0f) {
                armMovingUp = true;
            }
        }
        
        // Rotación automática del muñeco
        snowmanRotY += 0.3f;
        if (snowmanRotY > 360.0f) {
            snowmanRotY -= 360.0f;
        }
    }

    /////////////// Dibujar luz ///////////////////////
    public void drawLight(GL2 gl, GLUT glut) {
        gl.glMaterialfv(GL.GL_FRONT, GL2.GL_AMBIENT, colorYellow, 0);
        gl.glMaterialfv(GL.GL_FRONT, GL2.GL_DIFFUSE, colorYellow, 0);
        gl.glMaterialfv(GL.GL_FRONT, GL2.GL_SPECULAR, colorYellow, 0);
        gl.glMateriali(GL.GL_FRONT, GL2.GL_SHININESS, 100);
        gl.glMaterialfv(GL.GL_FRONT, GL2.GL_EMISSION, colorYellow, 0);
        
        gl.glPushMatrix();
        gl.glTranslatef(lightX, lightY, lightZ);
        glut.glutSolidSphere(0.2f, 20, 20);
        gl.glPopMatrix();
        
        gl.glMaterialfv(GL.GL_FRONT, GL2.GL_EMISSION, colorBlack, 0);
    }

    @Override
    public void dispose(GLAutoDrawable glad) {
        // Liberar recursos si es necesario
    }

    @Override
    public void display(GLAutoDrawable glad) {
        GL2 gl = glad.getGL().getGL2();
        
        // Limpiar buffers
        gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
        
        // Configurar proyección
        gl.glMatrixMode(GL_PROJECTION);
        gl.glLoadIdentity();
        glu.gluPerspective(45.0f, aspect, 0.1, 100.0);
        
        // Configurar vista de cámara
        glu.gluLookAt(camX, camY, camZ, 
                      0.0f, 0.0f, 0.0f, 
                      0.0, 1.0, 0.0);
        
        gl.glMatrixMode(GL_MODELVIEW);
        gl.glLoadIdentity();
        
        // Actualizar animación
        animate();
        
        // Actualizar posición de la luz
        float[] currentLightPos = {lightX, lightY, lightZ, 1.0f};
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, currentLightPos, 0);
        
        // Dibujar suelo
        drawGround(gl, glut);
        
        // Dibujar muñeco de nieve
        drawSnowman(gl, glut);
        
        // Dibujar fuente de luz
        drawLight(gl, glut);
        
        gl.glFlush();
    }

    @Override
    public void reshape(GLAutoDrawable glad, int x, int y, int width, int height) {
        GL2 gl = glad.getGL().getGL2();
        
        if (height == 0) {
            height = 1;
        }
        aspect = (float) width / height;
        
        gl.glViewport(0, 0, width, height);
    }

    /////////////// Main y configuración de ventana /////////////////////
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Crear el canvas OpenGL
                GLJPanel canvas = new SnowmanSimple();
                canvas.setPreferredSize(new Dimension(CANVAS_WIDTH, CANVAS_HEIGHT));
                
                // Crear animador
                final FPSAnimator animator = new FPSAnimator(canvas, FPS, true);
                
                // Crear ventana
                final JFrame frame = new JFrame();
                frame.setLayout(new FlowLayout());
                frame.getContentPane().add(canvas);
                frame.addKeyListener((KeyListener) canvas);
                
                // Configurar cierre de ventana
                frame.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        new Thread() {
                            @Override
                            public void run() {
                                if (animator.isStarted()) {
                                    animator.stop();
                                }
                                System.exit(0);
                            }
                        }.start();
                    }
                });
                
                frame.setTitle(TITLE);
                frame.pack();
                frame.setVisible(true);
                animator.start();
            }
        });
    }

    /////////////// Control con teclado /////////////////////
    @Override
    public void keyTyped(KeyEvent e) {
       
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        
        switch (keyCode) {
            // Movimiento de cámara (solo acercar/alejar)
            case KeyEvent.VK_I:  // Acercar
                camZ -= camSpeed;
                break;
            case KeyEvent.VK_K:  // Alejar
                camZ += camSpeed;
                break;
                
            // Movimiento de la luz (mantenido)
            case KeyEvent.VK_UP:
                lightY += lightSpeed;
                break;
            case KeyEvent.VK_DOWN:
                lightY -= lightSpeed;
                break;
            case KeyEvent.VK_LEFT:
                lightX -= lightSpeed;
                break;
            case KeyEvent.VK_RIGHT:
                lightX += lightSpeed;
                break;
            case KeyEvent.VK_W:
                lightZ -= lightSpeed;
                break;
            case KeyEvent.VK_S:
                lightZ += lightSpeed;
                break;
                
            // Velocidad de animación de brazos
            case KeyEvent.VK_PLUS:
            case KeyEvent.VK_ADD:
                armSwingSpeed += 0.2f;
                break;
            case KeyEvent.VK_MINUS:
            case KeyEvent.VK_SUBTRACT:
                armSwingSpeed = Math.max(0.2f, armSwingSpeed - 0.2f);
                break;
                
            // Resetear posición
            case KeyEvent.VK_R:
                camX = 0.0f;
                camY = 2.0f;
                camZ = 8.0f;
                lightX = 5f;
                lightY = 5f;
                lightZ = 5f;
                break;
        }
        
        // Forzar redibujado
        repaint();
    }

    @Override
    public void keyReleased(KeyEvent e) {
       
    }
}