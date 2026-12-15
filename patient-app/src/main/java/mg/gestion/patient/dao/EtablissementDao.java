package mg.gestion.patient.dao;
import mg.gestion.patient.model.Etablissement;
import mg.gestion.patient.util.Db;
import java.sql.*; import java.util.*;
public class EtablissementDao {
    public List<Etablissement> findAll() {
        String sql="SELECT id, nom, adresse FROM etablissement ORDER BY nom";
        List<Etablissement> list=new ArrayList<>();
        try (Connection c=Db.getConnection(); PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()) {
            while(rs.next()){ Etablissement e=new Etablissement(); e.setId(rs.getInt("id")); e.setNom(rs.getString("nom")); e.setAdresse(rs.getString("adresse")); list.add(e); }
        } catch(SQLException e){ throw new RuntimeException(e); }
        return list;
    }
    public Etablissement findById(int id){
        String sql="SELECT id, nom, adresse FROM etablissement WHERE id=?";
        try(Connection c=Db.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){ ps.setInt(1,id); try(ResultSet rs=ps.executeQuery()){ if(rs.next()){ Etablissement e=new Etablissement(); e.setId(rs.getInt("id")); e.setNom(rs.getString("nom")); e.setAdresse(rs.getString("adresse")); return e; } } }
        catch(SQLException e){ throw new RuntimeException(e); } return null;
    }
}
