package spring_security;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.zkoss.zul.Messagebox;

public class MyUserDetailsService implements UserDetailsService{

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		String q = "select * from emp where name = ? ";
		try(Connection con = MyConnection.getMyConnection()){
			if(con!= null) {
				PreparedStatement ps = con.prepareStatement(q);
				ps.setString(1, username);
				ResultSet rs = ps.executeQuery();
				if(rs.next()) {
					if(rs.getString("role").equals("admin")) {
						return new User(username,rs.getString(4), toGrantedAuthorities(new String[] {"ROLE_EDITOR"})); 
					}
					else {
						return new User(username,rs.getString(4), toGrantedAuthorities(new String[] {"ROLE_USER"}));
					}
				}
				else {
					Messagebox.show("Yor are not authorized to access the page");
					return null;
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
			Messagebox.show("error in db" + e.getMessage());
		}
		return null;
		
//		return new User("harish","harish1234", toGrantedAuthorities(new String[] {"ROLE_USER"}));  
		//return new User("harish","harish1234", toGrantedAuthorities(new String[] {"ROLE_USER"})); 
	}
	
	private static Collection< ? extends GrantedAuthority> toGrantedAuthorities(String[] authoStrs) {
		ArrayList<GrantedAuthority> arrList = new ArrayList<GrantedAuthority>(authoStrs.length);
		
		for(String gaStr : authoStrs) {
			arrList.add(new SimpleGrantedAuthority(gaStr));
		}
		return arrList;
 	}
	
	public static void main(String[] args) {
		MyUserDetailsService u1 = new MyUserDetailsService();
		System.out.println(u1.loadUserByUsername("harish"));
	}
}
