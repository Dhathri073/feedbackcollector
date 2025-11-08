public class Feedback {
    private String name;
    private String email;
    private String course;
    private String rating;
    private String feedback;
    
    public Feedback() {
    }
    
    public Feedback(String name, String email, String course, String rating, String feedback) {
        this.name = name;
        this.email = email;
        this.course = course;
        this.rating = rating;
        this.feedback = feedback;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getCourse() {
        return course;
    }
    
    public void setCourse(String course) {
        this.course = course;
    }
    
    public String getRating() {
        return rating;
    }
    
    public void setRating(String rating) {
        this.rating = rating;
    }
    
    public String getFeedback() {
        return feedback;
    }
    
    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
    
    @Override
    public String toString() {
        return "Feedback{name='" + name + "', email='" + email + "', course='" + course + 
               "', rating='" + rating + "', feedback='" + feedback + "'}";
    }
}














