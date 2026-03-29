package VirtualScrollLibrary;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class ScrollManager{

	private static Scanner scanner = new Scanner(System.in);

	static void resetScanner() {
		if (scanner != null) {
			scanner.close();
		}

		scanner= new Scanner(System.in);
	}

	public static void ScrollManagerUI(Account account) {
		
		
		int uploaderID = account.getID();
		int option = 0;
	
		
		while (option != 5){
			
			System.out.println("=================SCROLL MANAGER=================\n");
			System.out.println(" Option 1: Add New Digital Scrolls");
			System.out.println(" Option 2: Edit and Update Digital Scrolls");
			System.out.println(" Option 3: Remove Digital Scrolls");
			System.out.println(" Option 4: View my Scrolls");
			System.out.println(" Option 5: Quit\n");
			System.out.print(" Enter an option > ");
			while (!scanner.hasNextInt()) {
				System.out.println("Invalid input. Please enter a number.");
				System.out.print("> ");
				scanner.next(); 
			}
			option = scanner.nextInt();

			if(option == 1){
				scanner.nextLine();
				
				// name of scroll, uploader id, content
				System.out.println("Please enter your file name with extensions(.txt or .bin) > ");
				String fileName = scanner.nextLine();
				
				String basePath = System.getProperty("user.dir");
				String uploadsPath = FileProcessor.determineDir("uploads");
				String filePath = basePath + File.separator + uploadsPath + File.separator;

				File file = new File(filePath + fileName);
				
		        if (!file.exists()) {
		            System.out.println(" File not found try again :( ");
		            continue;
		            
		        }

		        try {
		            // Read the file as bytes
		        	System.out.println(" Please enter the name of your scroll > ");
					String scrollName = scanner.nextLine();
					
		            byte[] byteaValue = Files.readAllBytes(file.toPath());
					DatabaseManager.addScroll(scrollName, uploaderID, byteaValue);
					

		        } catch (IOException e) {
		            System.out.println(" Error reading file: " + e.getMessage());
		        }
		        
			}
			
			if(option == 2) {
				System.out.println("=================EDIT SCROLL=================\n");
				System.out.println(" Option 1: Edit Scroll's Name");
				System.out.println(" Option 2: Edit Scroll's contents");
				System.out.println(" Option 3: Back to Scroll Manager\n");
				System.out.print(" Enter an option > ");
				while (!scanner.hasNextInt()) {
					System.out.println("Invalid input. Please enter a number.");
					System.out.print("> ");
					scanner.next(); 
				}
				int esOption = scanner.nextInt();
				
				if(esOption == 1) {
					scanner.nextLine();
					
					if(DatabaseManager.checkUploaderId(uploaderID)) {
						List<Scroll>scrolls = DatabaseManager.getMyScrolls(uploaderID, "scroll_id", true);

						System.out.println("\n✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧Your Scrolls✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧");
						for(Scroll s : scrolls) {
							System.out.println(s);
						}
						System.out.println("✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧The End✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧\n");
						
						System.out.print(" Please choose the scroll id of the scroll whose name you want to change > ");
						while (!scanner.hasNextInt()) {
							System.out.println("Invalid input. Please enter a number.");
							System.out.print("> ");
							scanner.next(); 
						}
						int scrollId = scanner.nextInt();
						scanner.nextLine();
						
						Scroll target = null;
						for(Scroll s: scrolls) {
							if(s.getScrollID() == scrollId) {
								target = s;
								break;
							}
						}
						
						if(target == null) {
							System.out.println(" Invalid scroll id try again \n");
							continue;
						}
						
						System.out.print(" Please enter the new scroll name > ");
						String scrollName = scanner.nextLine();
						
						DatabaseManager.updateScrollName(scrollName, uploaderID, scrollId);
						
					}else {
						System.out.println(" Incorrect uploader id try again");
						continue;
					}
				}
				if(esOption == 2) {
					
					scanner.nextLine();
					
					if(DatabaseManager.checkUploaderId(uploaderID)) {
						List<Scroll>scrolls = DatabaseManager.getMyScrolls(uploaderID, "scroll_id", true);

						System.out.println("\n✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧Your Scrolls✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧");
						for(Scroll s : scrolls) {
							System.out.println(s);
						}
						System.out.println("✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧The End✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧\n");
						
						System.out.print("Please choose the scroll id of the scroll whose contents you want to change > ");
						while (!scanner.hasNextInt()) {
							System.out.println("Invalid input. Please enter a number.");
							System.out.print("> ");
							scanner.next(); 
						}
						int scrollId = scanner.nextInt();
						scanner.nextLine();
												
						Scroll target = null;
						for(Scroll s: scrolls) {
							if(s.getScrollID() == scrollId) {
								target = s;
								break;
							}
						}
						
						if(target == null) {
							System.out.println(" Invalid scroll id try again \n");
							continue;
						}
						
						System.out.print(" Please enter the new scroll contents > ");
						String scrollContents = scanner.nextLine();
						byte[] contents = scrollContents.getBytes();
						
						DatabaseManager.updateScrollContents(contents, uploaderID, scrollId);
						
						
					}else {
						System.out.println(" Incorrect uploader id try again");
						continue;
					}
				}
				if(esOption == 3) {
					continue;
				}
				
			
				 
			}
			
			if(option == 3) {
				scanner.nextLine();
			
				
				if(DatabaseManager.checkUploaderId(uploaderID)) {
					List<Scroll>scrolls = DatabaseManager.getMyScrolls(uploaderID, "scroll_id", true);

					System.out.println("\n✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧Your Scrolls✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧");
					for(Scroll s : scrolls) {
						System.out.println(s);
					}
					System.out.println("✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧The End✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧\n");
					
					System.out.print(" Please choose the scroll id of the scroll you want to delete > ");
					while (!scanner.hasNextInt()) {
						System.out.println("Invalid input. Please enter a number.");
						System.out.print("> ");
						scanner.next(); 
					}
					int scrollId = scanner.nextInt();
					scanner.nextLine();
					
					Scroll target = null;
					for(Scroll s: scrolls) {
						if(s.getScrollID() == scrollId) {
							target = s;
							break;
						}
					}
					
					if(target == null) {
						System.out.println(" Invalid scroll id try again \n");
						continue;
					}
					
					DatabaseManager.deleteScrolls(scrollId, uploaderID);
					
				}
				else {
					System.out.println(" Invalid uploader id try again\n");
					continue;
				}
			}if(option == 4) {
				ArrayList<Scroll>scrolls = DatabaseManager.getMyScrolls(uploaderID, "scroll_id", true);
				System.out.println("\n✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧Your Scrolls✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧");
				for(Scroll s : scrolls) {
					System.out.println(s);
				}
				System.out.println("✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧The End✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧\n");
				
				continue;
			}
			
			if(option == 5) {
				
				System.out.println("\n✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧Exiting the Library✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧✩₊˚.⋆☾⋆⁺₊✧");
				return;
			}
			
		}
	}

}
