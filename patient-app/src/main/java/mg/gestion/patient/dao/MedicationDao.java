package mg.gestion.patient.dao;
import mg.gestion.patient.model.Medication;
import mg.gestion.patient.util.Db;
import java.sql.*; import java.util.*;
public class MedicationDao {
    public List<Medication> findAll() {
        String sql="SELECT id, libelle FROM medication ORDER BY libelle";
        List<Medication> list=new ArrayList<>();
        try (Connection c=Db.getConnection(); PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()) {
            while(rs.next()){ Medication m=new Medication(); m.setId(rs.getInt("id")); m.setLibelle(rs.getString("libelle")); list.add(m); }
        } catch(SQLException e){ throw new RuntimeException(e); }
        return list;
    }
}
