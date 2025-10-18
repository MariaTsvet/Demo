package nntc.tsvetkova.isip.demotsvetkova;

public class User {
    private int userid;
    private String usersurname;
    private String username;
    private String userpatronymic;
    private String userlogin;
    private String userpassword;
    private int userrole;

    public User(int userid, String usersurname, String username, String userpatronymic, String userlogin, String userpassword, int userrole) {
        this.userid = userid;
        this.usersurname = usersurname;
        this.username = username;
        this.userpatronymic = userpatronymic;
        this.userlogin = userlogin;
        this.userpassword = userpassword;
        this.userrole = userrole;
    }

    public int getUserid() {
        return userid;
    }

    public String getUserlogin() {
        return userlogin;
    }

    public String getUserpassword() {
        return userpassword;
    }

    public int getRole() {
        return userrole;
    }

}

