package equipe;

import robocode.*;
import java.awt.Color;

/**
 * WallBot
 *
 * Papel:
 * - Sobrevivência
 * - Controle de espaço
 * - Patrulhamento das bordas da arena
 *
 * Estratégia:
 * O robô percorre continuamente as paredes da arena.
 * Isso reduz a quantidade de direções pelas quais ele pode ser atacado,
 * já que uma das laterais está sempre protegida pela parede.
 *
 * Enquanto se move, ele escaneia inimigos e atira.
 */
public class WallBot extends TeamRobot {

    /**
     * Indica se devemos fazer uma varredura adicional.
     * Isso ajuda a encontrar inimigos enquanto estamos nos movendo.
     */
    private boolean peek;

    /**
     * Distância usada para atravessar praticamente toda a arena.
     */
    private double moveAmount;

    @Override
    public void run() {

        // Personalização visual do robô
        setBodyColor(Color.red);
        setGunColor(Color.black);
        setRadarColor(Color.red);
        setBulletColor(Color.red);
        setScanColor(Color.red);

        // Obtém o maior lado da arena
        moveAmount = Math.max(
                getBattleFieldWidth(),
                getBattleFieldHeight());

        peek = false;

        /*
         * Alinha o robô com uma parede.
         *
         * Exemplo:
         * Se estiver apontando para 43 graus,
         * gira 43 graus para ficar alinhado.
         */
        turnLeft(getHeading() % 90);

        // Vai até a parede
        ahead(moveAmount);

        peek = true;

        /*
         * Mantém o canhão apontado para o centro da arena.
         *
         * Como estamos na borda,
         * a maioria dos inimigos estará para dentro.
         */
        turnGunRight(90);

        // Começa a seguir a parede
        turnRight(90);

        while (true) {

            peek = true;

            /*
             * Anda quase o comprimento inteiro da parede.
             *
             * Os 50 pixels evitam ficar preso
             * em quinas da arena.
             */
            ahead(moveAmount - 50);

            peek = false;

            // Passa para a próxima parede
            turnRight(90);
        }
    }

    @Override
    public void onScannedRobot(ScannedRobotEvent e) {

        // Nunca atacar o companheiro
        if (isTeammate(e.getName()))
            return;

        /*
         * Potência variável:
         *
         * Distância curta -> mais dano
         * Distância longa -> economiza energia
         */
        if (e.getDistance() < 100) {

            fire(3);

        } else if (e.getDistance() < 300) {

            fire(2);

        } else {

            fire(1);
        }

        /*
         * Realiza uma nova varredura imediatamente.
         *
         * Isso aumenta a chance de manter
         * o inimigo detectado.
         */
        if (peek) {
            scan();
        }
    }

    @Override
    public void onHitRobot(HitRobotEvent e) {

        // Ignora colisões com aliados
        if (isTeammate(e.getName()))
            return;

        // Aproveita a proximidade para causar dano máximo
        fire(3);

        /*
         * Se o inimigo estiver na frente,
         * recuamos.
         *
         * Se estiver atrás,
         * avançamos.
         *
         * O objetivo é evitar ficar preso.
         */
        if (e.getBearing() > -90 &&
            e.getBearing() < 90) {

            back(120);

        } else {

            ahead(120);
        }
    }

    @Override
    public void onHitByBullet(HitByBulletEvent e) {

        /*
         * Pequena esquiva aleatória.
         *
         * Não altera a estratégia principal,
         * mas dificulta tiros consecutivos.
         */
        if (Math.random() > 0.5) {

            ahead(40);

        } else {

            back(40);
        }
    }

    @Override
    public void onHitWall(HitWallEvent e) {

        /*
         * Segurança adicional.
         *
         * Caso algo dê errado,
         * o robô volta a seguir a parede.
         */
        turnRight(90);
    }
}