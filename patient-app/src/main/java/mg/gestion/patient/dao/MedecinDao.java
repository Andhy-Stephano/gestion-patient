package mg.gestion.patient.dao;
import mg.gestion.patient.model.Medecin;
import mg.gestion.patient.util.Db;
import java.sql.*; import java.util.*;
public class MedecinDao {
    public List<Medecin> findAll() {
        String sql="SELECT id, nom, prenom, specialite FROM medecin ORDER BY nom, prenom";
        List<Medecin> list=new ArrayList<>();
        try (Connection c=Db.getConnection(); PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()) {
            while(rs.next()){ list.add(map(rs)); }
        } catch(SQLException e){ throw new RuntimeException(e); }
        return list;
    }
    public Medecin findById(int id){
        String sql="SELECT id, nom, prenom, specialite FROM medecin WHERE id=?";
        try(Connection c=Db.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){ ps.setInt(1,id); try(ResultSet rs=ps.executeQuery()){ if(rs.next()) return map(rs); } }
        catch(SQLException e){ throw new RuntimeException(e); } return null;
    }
    private Medecin map(ResultSet rs) throws SQLException { Medecin m=new Medecin(); m.setId(rs.getInt("id")); m.setNom(rs.getString("nom")); m.setPrenom(rs.getString("prenom")); m.setSpecialite(rs.getString("specialite")); return m; }
}
