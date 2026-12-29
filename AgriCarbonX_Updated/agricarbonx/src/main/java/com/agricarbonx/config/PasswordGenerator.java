
package com.agricarbonx.config;

import java.util.Scanner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {

	public static void main(String[] args) {

		Scanner sc = new Scanner(System.in);

		System.out.print("Enter your new password: ");
		String password = sc.nextLine();

		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

		String encryptedPassword = encoder.encode(password);

		System.out.println("Encrypted password:");
		System.out.println(encryptedPassword);

		sc.close();
	}
}
