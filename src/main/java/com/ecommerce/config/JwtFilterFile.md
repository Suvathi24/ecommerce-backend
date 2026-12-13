UserDetailsService	Loads user details from the database

doFilterInternal()This is the main method.
Whenever a request reaches this filter, Spring executes this method.
Understand the parameters:
Parameter	Meaning
request	Incoming HTTP request
response	HTTP response
filterChain	Allows the request to continue to the next filter

UsernamePasswordAuthenticationToken
This creates a Spring Security authentication object.
Understand the three parameters:
Parameter	Value	Meaning
Principal	userDetails	Who is the user?
Credentials	null	No password needed again
Authorities	userDetails.getAuthorities()	What permissions does the user have?
Why null credentials?
The user has already proved their identity through the signed JWT. We don't need to store their password in the authentication object.