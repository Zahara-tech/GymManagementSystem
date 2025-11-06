
public class GymApp {
	public static void main(String[] args) {
		javax.swing.SwingUtilities.invokeLater(() -> {
            
            // Load the datastore first
            DataStore store = DataStore.load();
            
			// Pass the store to the login dialog
			LoginDialog login = new LoginDialog(null, store);
			login.setVisible(true);

			if (login.isSucceeded()) {
				User user = login.getLoggedInUser(); // Get the logged-in User
                
                // Pass the user and store to the MainFrame
				MainFrame frame = new MainFrame(user, store);
				frame.setLocationRelativeTo(null);
				frame.setVisible(true);
			} else {
				System.exit(0);
			}
		});
	}
}