package at.example.employment.exception;

public class ResourceConflictException extends RuntimeException{
	public ResourceConflictException(String msg)
	{
		super(msg);
	}
}
