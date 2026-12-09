/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.facility;

import medflow.components.UITheme;

public class ClinicDashboard extends FacilityDashboardBase {

    public ClinicDashboard() {
        super(
                "MediFlow - Clinic Dashboard",
                "Clinic Dashboard",
                "Clinic",
                UITheme.CLINIC_PRIMARY,
                UITheme.CLINIC_DARK
        );
    }
}