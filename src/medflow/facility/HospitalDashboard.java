/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.facility;

import medflow.components.UITheme;

public class HospitalDashboard extends FacilityDashboardBase {

    public HospitalDashboard() {
        super(
                "MediFlow - Hospital Dashboard",
                "Hospital Dashboard",
                "Hospital",
                UITheme.HOSPITAL_PRIMARY,
                UITheme.HOSPITAL_DARK
        );
    }
}
