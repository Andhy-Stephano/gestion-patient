package mg.gestion.patient.dao;
import mg.gestion.patient.model.Parametre;
import mg.gestion.patient.util.Db;
import java.sql.*; import java.util.*;
public class ParametreDao {
    public List<Parametre> findAll() {
        String sql="SELECT id, libelle, unite FROM parametre ORDER BY id";
        List<Parametre> list=new ArrayList<>();
        try (Connection c=Db.getConnection(); PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()) {
            while(rs.next()){ Parametre p=new Parametre(); p.setId(rs.getInt("id")); p.setLibelle(rs.getString("libelle")); p.setUnite(rs.getString("unite")); list.add(p); }
        } catch(SQLException e){ throw new RuntimeException(e); }
        return list;
    }
}
