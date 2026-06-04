package equipe;

import robocode.*;
import java.awt.*;

import static robocode.util.Utils.normalRelativeAngleDegrees;

/**
 * TrackerBot
 *
 * Papel:
 * - Ataque principal da equipe
 * - Caçador de alvos
 *
 * Estratégia:
 * Escolhe um alvo e continua perseguindo
 * esse alvo até destruí-lo.
 *
 * Enquanto o WallBot sobrevive nas bordas,
 * o Tracker procura causar a maior parte
 * do dano da equipe.
 */
public class TrackerBot extends TeamRobot {

    /**
     * Conta quantos ciclos passamos sem encontrar o alvo.
     */
    private int count = 0;

    /**
     * Quantidade de rotação do canhão.
     */
    private double gunTurnAmt;

    /**
     * Nome do alvo atualmente rastreado.
     */
    private String trackName;

    @Override
    public void run() {

        // Personalização visual
        setBodyColor(Color.red);
        setGunColor(Color.black);
        setRadarColor(Color.red);
        setBulletColor(Color.red);
        setScanColor(Color.red);

        trackName = null;

        /*
         * Permite girar o robô sem mover o canhão.
         *
         * Isso melhora a precisão.
         */
        setAdjustGunForRobotTurn(true);

        gunTurnAmt = 10;

        while (true) {

            /*
             * Movimento de busca.
             *
             * O canhão fica varrendo a arena
             * até encontrar alguém.
             */
            turnGunRight(gunTurnAmt);

            count++;

            if (count > 2)
                gunTurnAmt = -10;

            if (count > 5)
                gunTurnAmt = 10;

            /*
             * Se passarmos muito tempo sem ver
             * o alvo atual, desistimos dele.
             */
            if (count > 11)
                trackName = null;
        }
    }

    @Override
    public void onScannedRobot(ScannedRobotEvent e) {

        // Nunca atacar o companheiro
        if (isTeammate(e.getName()))
            return;

        /*
         * Se já estamos perseguindo alguém,
         * ignoramos os demais inimigos.
         */
        if (trackName != null &&
            !trackName.equals(e.getName()))
            return;

        /*
         * Primeiro inimigo encontrado
         * vira nosso alvo.
         */
        if (trackName == null) {

            trackName = e.getName();

            out.println("Tracking " + trackName);
        }

        count = 0;

        /*
         * Inimigo distante:
         * aproximar agressivamente.
         */
        if (e.getDistance() > 150) {

            gunTurnAmt =
                normalRelativeAngleDegrees(
                    e.getBearing()
                    + (getHeading() - getRadarHeading()));

            turnGunRight(gunTurnAmt);

            turnRight(e.getBearing());

            ahead(e.getDistance() - 140);

            return;
        }

        /*
         * Ajuste fino da mira.
         */
        gunTurnAmt =
            normalRelativeAngleDegrees(
                e.getBearing()
                + (getHeading() - getRadarHeading()));

        turnGunRight(gunTurnAmt);

        /*
         * Controle de energia.
         *
         * Evita desperdiçar energia
         * quando estamos enfraquecidos.
         */
        if (getEnergy() < 15) {

            fire(1);

        } else if (e.getDistance() < 75) {

            fire(3);

        } else if (e.getDistance() < 250) {

            fire(2);

        } else {

            fire(1);
        }

        /*
         * Evita ficar encostado no alvo.
         *
         * Isso reduz colisões e melhora
         * a mobilidade.
         */
        if (e.getDistance() < 100) {

            if (e.getBearing() > -90 &&
                e.getBearing() <= 90) {

                back(40);

            } else {

                ahead(40);
            }
        }

        // Continua rastreando imediatamente
        scan();
    }

    @Override
    public void onHitRobot(HitRobotEvent e) {

        if (isTeammate(e.getName()))
            return;

        /*
         * Colisão geralmente significa
         * que o alvo está muito próximo.
         */
        trackName = e.getName();

        gunTurnAmt =
            normalRelativeAngleDegrees(
                e.getBearing()
                + (getHeading() - getRadarHeading()));

        turnGunRight(gunTurnAmt);

        fire(3);

        // Recuar para evitar travamentos
        back(50);
    }

    @Override
    public void onHitWall(HitWallEvent e) {

        /*
         * Recuperação simples.
         *
         * Sai da parede e procura
         * um novo alvo.
         */
        back(120);

        turnRight(90);

        trackName = null;
    }

    @Override
    public void onHitByBullet(HitByBulletEvent e) {

        /*
         * Pequena mudança de direção.
         *
         * Tenta dificultar tiros repetidos.
         */
        if (Math.random() > 0.5) {

            turnRight(30);

        } else {

            turnLeft(30);
        }
    }

    @Override
    public void onRobotDeath(RobotDeathEvent e) {

        /*
         * Se o alvo morreu,
         * precisamos procurar outro.
         */
        if (e.getName().equals(trackName)) {

            trackName = null;

            count = 12;
        }
    }

    @Override
    public void onWin(WinEvent e) {

        /*
         * Dança da vitória.
         */
        for (int i = 0; i < 20; i++) {

            turnRight(30);
            turnLeft(30);
        }
    }
}