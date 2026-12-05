
package com.transport;

import com.transport.controller.JourneyPlannerController;
import com.transport.repository.SampleTransportRepository;

import javax.swing.SwingUtilities;

public class JourneyPlannerApp {

    public static void main(String[] args) {

        System.out.println("Starting Journey Planner GUI...");

        SwingUtilities.invokeLater(() -> {

            try {

                SampleTransportRepository repository =
                    new SampleTransportRepository();

                JourneyPlannerController controller =
                    new JourneyPlannerController(repository);

                controller.show();

                System.out.println("GUI window displayed successfully.");

            } catch (Exception e) {

                System.out.println("GUI failed to launch:");
                e.printStackTrace();

            }

        });
    }
}
