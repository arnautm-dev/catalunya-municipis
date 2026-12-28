package com.arnautmdev.rodamon.data.catalog

import com.arnautmdev.rodamon.data.model.Municipality

object CataloniaMunicipalities {

    val all: List<Municipality> = listOf(
        // Barcelonès
        Municipality("08019", "Barcelona", "Barcelonès", 1660122, 101.35, 41.3874, 2.1686, "Àmbit Metropolità"),
        Municipality("08101", "L'Hospitalet de Llobregat", "Barcelonès", 274455, 12.40, 41.3597, 2.1003, "Àmbit Metropolità"),
        Municipality("08015", "Badalona", "Barcelonès", 225957, 21.17, 41.4500, 2.2474, "Àmbit Metropolità"),
        Municipality("08245", "Santa Coloma de Gramenet", "Barcelonès", 119862, 7.00, 41.4515, 2.2081, "Àmbit Metropolità"),
        Municipality("08194", "Sant Adrià de Besòs", "Barcelonès", 37447, 3.87, 41.4307, 2.2185, "Àmbit Metropolità"),

        // Maresme
        Municipality("08172", "Premià de Mar", "Maresme", 29406, 2.11, 41.4919, 2.3621, "Àmbit Metropolità"),
        Municipality("08121", "Mataró", "Maresme", 129870, 22.57, 41.5381, 2.4447, "Àmbit Metropolità"),
        Municipality("08006", "Arenys de Mar", "Maresme", 16155, 6.84, 41.5819, 2.5499, "Àmbit Metropolità"),
        Municipality("08035", "Calella", "Maresme", 19862, 8.01, 41.6133, 2.6600, "Àmbit Metropolità"),
        Municipality("08040", "Canet de Mar", "Maresme", 15000, 5.56, 41.5897, 2.5817, "Àmbit Metropolità"),
        Municipality("08118", "El Masnou", "Maresme", 24181, 3.44, 41.4797, 2.3183, "Àmbit Metropolità"),
        Municipality("08219", "Sant Pol de Mar", "Maresme", 5800, 7.52, 41.6019, 2.6253, "Àmbit Metropolità"),
        Municipality("08163", "Pineda de Mar", "Maresme", 28750, 10.75, 41.6272, 2.6889, "Àmbit Metropolità"),
        Municipality("08110", "Malgrat de Mar", "Maresme", 19200, 8.82, 41.6458, 2.7422, "Àmbit Metropolità"),
        Municipality("08264", "Tossa de Mar", "Selva", 6100, 38.63, 41.7197, 2.9306, "Comarques Gironines"),
        Municipality("08304", "Vilassar de Mar", "Maresme", 21067, 4.01, 41.5036, 2.3922, "Àmbit Metropolità"),
        Municipality("08003", "Alella", "Maresme", 10150, 9.69, 41.4950, 2.2950, "Àmbit Metropolità"),
        Municipality("08276", "Teià", "Maresme", 6700, 6.63, 41.4997, 2.3239, "Àmbit Metropolità"),

        // Vallès Occidental
        Municipality("08187", "Sabadell", "Vallès Occidental", 218300, 37.89, 41.5463, 2.1086, "Àmbit Metropolità"),
        Municipality("08279", "Terrassa", "Vallès Occidental", 225277, 70.16, 41.5632, 2.0089, "Àmbit Metropolità"),
        Municipality("08205", "Sant Cugat del Vallès", "Vallès Occidental", 97530, 48.23, 41.4735, 2.0852, "Àmbit Metropolità"),
        Municipality("08184", "Rubí", "Vallès Occidental", 80044, 32.30, 41.4923, 2.0329, "Àmbit Metropolità"),
        Municipality("08266", "Cerdanyola del Vallès", "Vallès Occidental", 57740, 30.63, 41.4911, 2.1408, "Àmbit Metropolità"),
        Municipality("08120", "Matadepera", "Vallès Occidental", 9800, 25.37, 41.6025, 2.0278, "Àmbit Metropolità"),

        // Vallès Oriental
        Municipality("08096", "Granollers", "Vallès Oriental", 63092, 14.87, 41.6079, 2.2876, "Àmbit Metropolità"),
        Municipality("08124", "Mollet del Vallès", "Vallès Oriental", 51824, 10.82, 41.5403, 2.2133, "Àmbit Metropolità"),
        Municipality("08046", "Cardedeu", "Vallès Oriental", 18900, 12.14, 41.6406, 2.3589, "Àmbit Metropolità"),
        Municipality("08202", "Sant Celoni", "Vallès Oriental", 18400, 65.18, 41.6897, 2.4894, "Àmbit Metropolità"),
        Municipality("08033", "Caldes de Montbui", "Vallès Oriental", 18200, 37.56, 41.6344, 2.1628, "Àmbit Metropolità"),

        // Baix Llobregat
        Municipality("08073", "Cornellà de Llobregat", "Baix Llobregat", 90302, 6.99, 41.3574, 2.0706, "Àmbit Metropolità"),
        Municipality("08200", "Sant Boi de Llobregat", "Baix Llobregat", 83919, 21.48, 41.3436, 2.0366, "Àmbit Metropolità"),
        Municipality("08056", "Castelldefels", "Baix Llobregat", 68427, 12.87, 41.2800, 1.9766, "Àmbit Metropolità"),
        Municipality("08089", "Gavà", "Baix Llobregat", 47593, 30.76, 41.3061, 2.0014, "Àmbit Metropolità"),
        Municipality("08169", "El Prat de Llobregat", "Baix Llobregat", 65532, 31.17, 41.3278, 2.0947, "Àmbit Metropolità"),
        Municipality("08114", "Martorell", "Baix Llobregat", 28760, 12.84, 41.4744, 1.9306, "Àmbit Metropolità"),

        // Garraf
        Municipality("08270", "Sitges", "Garraf", 31954, 43.85, 41.2372, 1.8059, "Penedès"),
        Municipality("08307", "Vilanova i la Geltrú", "Garraf", 68897, 33.99, 41.2242, 1.7259, "Penedès"),
        Municipality("08211", "Sant Pere de Ribes", "Garraf", 31786, 40.71, 41.2589, 1.7731, "Penedès"),

        // Alt Penedès
        Municipality("08305", "Vilafranca del Penedès", "Alt Penedès", 40885, 19.63, 41.3461, 1.6971, "Penedès"),
        Municipality("08240", "Sant Sadurní d'Anoia", "Alt Penedès", 12915, 18.97, 41.4258, 1.7850, "Penedès"),

        // Baix Penedès
        Municipality("43163", "El Vendrell", "Baix Penedès", 39601, 36.82, 41.2200, 1.5356, "Penedès"),
        Municipality("43037", "Calafell", "Baix Penedès", 30631, 20.40, 41.2000, 1.5689, "Penedès"),

        // Anoia
        Municipality("08102", "Igualada", "Anoia", 41164, 8.12, 41.5786, 1.6172, "Penedès"),
        Municipality("08164", "Piera", "Anoia", 17203, 57.11, 41.5228, 1.7478, "Penedès"),

        // Bages
        Municipality("08113", "Manresa", "Bages", 78877, 41.66, 41.7250, 1.8233, "Catalunya Central"),
        Municipality("08047", "Cardona", "Bages", 4575, 66.70, 41.9142, 1.6811, "Catalunya Central"),
        Municipality("08135", "Monistrol de Montserrat", "Bages", 3168, 11.77, 41.6094, 1.8442, "Catalunya Central"),

        // Berguedà
        Municipality("08022", "Berga", "Berguedà", 16913, 22.56, 42.1044, 1.8464, "Catalunya Central"),
        Municipality("08016", "Bagà", "Berguedà", 2167, 43.13, 42.2528, 1.8622, "Catalunya Central"),

        // Osona
        Municipality("08298", "Vic", "Osona", 48496, 30.92, 41.9304, 2.2546, "Catalunya Central"),
        Municipality("08188", "Roda de Ter", "Osona", 6740, 2.23, 41.9806, 2.3094, "Catalunya Central"),
        Municipality("08285", "Torelló", "Osona", 14902, 13.48, 42.0478, 2.2633, "Catalunya Central"),
        Municipality("08186", "Rupit i Pruit", "Osona", 280, 47.82, 42.0253, 2.4664, "Catalunya Central"),

        // Moianès
        Municipality("08138", "Moià", "Moianès", 6665, 75.29, 41.8111, 2.0972, "Catalunya Central"),

        // Solsonès
        Municipality("25207", "Solsona", "Solsonès", 9308, 17.70, 41.9942, 1.5175, "Catalunya Central"),

        // Gironès
        Municipality("17079", "Girona", "Gironès", 104320, 39.14, 41.9794, 2.8214, "Comarques Gironines"),
        Municipality("17186", "Salt", "Gironès", 33242, 6.61, 41.9756, 2.7908, "Comarques Gironines"),
        Municipality("17044", "Cassà de la Selva", "Gironès", 10762, 45.16, 41.8894, 2.8744, "Comarques Gironines"),

        // Alt Empordà
        Municipality("17066", "Figueres", "Alt Empordà", 47879, 19.31, 42.2666, 2.9616, "Comarques Gironines"),
        Municipality("17032", "Cadaqués", "Alt Empordà", 2906, 26.44, 42.2889, 3.2781, "Comarques Gironines"),
        Municipality("17152", "Roses", "Alt Empordà", 19921, 45.91, 42.2622, 3.1764, "Comarques Gironines"),
        Municipality("17062", "L'Escala", "Alt Empordà", 10554, 16.31, 42.1256, 3.1333, "Comarques Gironines"),
        Municipality("17092", "Llançà", "Alt Empordà", 4892, 27.98, 42.3622, 3.1525, "Comarques Gironines"),

        // Baix Empordà
        Municipality("17022", "La Bisbal d'Empordà", "Baix Empordà", 11385, 20.58, 41.9592, 3.0378, "Comarques Gironines"),
        Municipality("17118", "Palafrugell", "Baix Empordà", 23628, 26.93, 41.9175, 3.1631, "Comarques Gironines"),
        Municipality("17117", "Palamós", "Baix Empordà", 18480, 14.01, 41.8483, 3.1292, "Comarques Gironines"),
        Municipality("17013", "Begur", "Baix Empordà", 4177, 20.73, 41.9542, 3.2089, "Comarques Gironines"),
        Municipality("17124", "Pals", "Baix Empordà", 2534, 25.81, 41.9711, 3.1497, "Comarques Gironines"),
        Municipality("17160", "Sant Feliu de Guíxols", "Baix Empordà", 22751, 16.23, 41.7808, 3.0289, "Comarques Gironines"),

        // La Selva
        Municipality("17023", "Blanes", "Selva", 41653, 17.68, 41.6742, 2.7903, "Comarques Gironines"),
        Municipality("17095", "Lloret de Mar", "Selva", 41559, 48.71, 41.6999, 2.8456, "Comarques Gironines"),
        Municipality("17180", "Santa Coloma de Farners", "Selva", 13624, 70.68, 41.8633, 2.6656, "Comarques Gironines"),

        // Garrotxa
        Municipality("17114", "Olot", "Garrotxa", 37487, 29.00, 42.1822, 2.4889, "Comarques Gironines"),
        Municipality("17019", "Besalú", "Garrotxa", 2544, 4.92, 42.1986, 2.6997, "Comarques Gironines"),
        Municipality("17184", "Santa Pau", "Garrotxa", 1599, 48.98, 42.1447, 2.5719, "Comarques Gironines"),

        // Pla de l'Estany
        Municipality("17015", "Banyoles", "Pla de l'Estany", 20506, 11.12, 42.1194, 2.7664, "Comarques Gironines"),

        // Ripollès
        Municipality("17147", "Ripoll", "Ripollès", 10632, 73.68, 42.1997, 2.1903, "Comarques Gironines"),
        Municipality("17036", "Camprodon", "Ripollès", 2469, 103.40, 42.3119, 2.3653, "Comarques Gironines"),
        Municipality("17145", "Ribes de Freser", "Ripollès", 1841, 41.94, 42.3061, 2.1681, "Comarques Gironines"),

        // Cerdanya
        Municipality("17141", "Puigcerdà", "Cerdanya", 9912, 18.62, 42.4317, 1.9286, "Alt Pirineu i Aran"),
        Municipality("25051", "Bellver de Cerdanya", "Cerdanya", 2260, 98.17, 42.3711, 1.7764, "Alt Pirineu i Aran"),

        // Alt Urgell
        Municipality("25203", "La Seu d'Urgell", "Alt Urgell", 12568, 15.17, 42.3586, 1.4622, "Alt Pirineu i Aran"),

        // Pallars Jussà
        Municipality("25234", "Tremp", "Pallars Jussà", 5948, 302.80, 42.1672, 0.8950, "Alt Pirineu i Aran"),

        // Pallars Sobirà
        Municipality("25209", "Sort", "Pallars Sobirà", 2196, 105.05, 42.4111, 1.1292, "Alt Pirineu i Aran"),
        Municipality("25082", "Espot", "Pallars Sobirà", 374, 97.37, 42.5778, 1.0883, "Alt Pirineu i Aran"),

        // Alta Ribagorça
        Municipality("25173", "El Pont de Suert", "Alta Ribagorça", 2365, 148.10, 42.4086, 0.7411, "Alt Pirineu i Aran"),
        Municipality("25043", "La Vall de Boí", "Alta Ribagorça", 1076, 219.50, 42.5214, 0.8336, "Alt Pirineu i Aran"),

        // Val d'Aran
        Municipality("25243", "Vielha e Mijaran", "Val d'Aran", 5736, 211.74, 42.7058, 0.7969, "Alt Pirineu i Aran"),

        // Tarragonès
        Municipality("43148", "Tarragona", "Tarragonès", 138262, 57.88, 41.1189, 1.2445, "Camp de Tarragona"),
        Municipality("43905", "Salou", "Tarragonès", 30224, 15.13, 41.0766, 1.1394, "Camp de Tarragona"),
        Municipality("43142", "Altafulla", "Tarragonès", 5773, 7.00, 41.1422, 1.3761, "Camp de Tarragona"),

        // Baix Camp
        Municipality("43123", "Reus", "Baix Camp", 108479, 52.82, 41.1561, 1.1069, "Camp de Tarragona"),
        Municipality("43038", "Cambrils", "Baix Camp", 36368, 35.26, 41.0669, 1.0594, "Camp de Tarragona"),
        Municipality("43092", "Mont-roig del Camp", "Baix Camp", 13684, 63.34, 41.0875, 0.9589, "Camp de Tarragona"),

        // Alt Camp
        Municipality("43161", "Valls", "Alt Camp", 25014, 55.28, 41.2861, 1.2500, "Camp de Tarragona"),

        // Conca de Barberà
        Municipality("43086", "Montblanc", "Conca de Barberà", 7487, 91.11, 41.3764, 1.1619, "Camp de Tarragona"),

        // Priorat
        Municipality("43055", "Falset", "Priorat", 2816, 31.60, 41.1469, 0.8197, "Camp de Tarragona"),
        Municipality("43144", "Siurana", "Priorat", 180, 12.10, 41.2581, 0.9325, "Camp de Tarragona"),

        // Baix Ebre
        Municipality("43155", "Tortosa", "Baix Ebre", 34473, 218.45, 40.8125, 0.5214, "Terres de l'Ebre"),
        Municipality("43901", "Deltebre", "Baix Ebre", 11859, 107.35, 40.7197, 0.7128, "Terres de l'Ebre"),

        // Montsià
        Municipality("43014", "Amposta", "Montsià", 22196, 138.30, 40.7103, 0.5806, "Terres de l'Ebre"),
        Municipality("43136", "La Ràpita", "Montsià", 15346, 53.69, 40.6186, 0.5928, "Terres de l'Ebre"),

        // Ribera d'Ebre
        Municipality("43093", "Móra d'Ebre", "Ribera d'Ebre", 5603, 45.14, 41.0928, 0.6406, "Terres de l'Ebre"),
        Municipality("43084", "Miravet", "Ribera d'Ebre", 701, 32.30, 41.0378, 0.5986, "Terres de l'Ebre"),

        // Terra Alta
        Municipality("43064", "Gandesa", "Terra Alta", 3129, 71.20, 41.0531, 0.4383, "Terres de l'Ebre"),

        // Segrià
        Municipality("25120", "Lleida", "Segrià", 143094, 212.30, 41.6176, 0.6200, "Ponent"),
        Municipality("25008", "Alcarràs", "Segrià", 9964, 114.32, 41.5633, 0.5250, "Ponent"),

        // Noguera
        Municipality("25040", "Balaguer", "Noguera", 17460, 57.32, 41.7900, 0.8056, "Ponent"),

        // Pla d'Urgell
        Municipality("25137", "Mollerussa", "Pla d'Urgell", 15218, 7.05, 41.6297, 0.8939, "Ponent"),

        // Urgell
        Municipality("25217", "Tàrrega", "Urgell", 18268, 88.42, 41.6467, 1.1394, "Ponent"),

        // Segarra
        Municipality("25072", "Cervera", "Segarra", 9440, 55.20, 41.6694, 1.2711, "Ponent"),

        // Garrigues
        Municipality("25058", "Les Borges Blanques", "Garrigues", 6260, 61.56, 41.5186, 0.8692, "Ponent")
    )

    val byId: Map<String, Municipality> = all.associateBy { it.id }
    val totalCount: Int = all.size
    val allComarques: List<String> = all.map { it.comarca }.distinct().sorted()
    val totalComarques: Int = allComarques.size
    val allRegions: List<String> = all.map { it.region }.distinct().sorted()
}
