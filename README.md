# Hello Cloud (Java)

A small Java web server that prints which machine it is running on. We run the
same code from GitHub on a local virtual machine and on an AWS EC2 instance.
It uses only the Java standard library.

Replace `YOUR_EC2_IP` with your own value.

## 1. Put it on GitHub

1. On github.com, create a **public** repository named `hello-cloud-java`, with no README.
2. Click **uploading an existing file**, drag in `HelloCloud.java` and `README.md`, and commit.

Screenshot 1: the repository page.

## 2. Run it on the local VM (Linux Mint)

```bash
sudo apt update
sudo apt install -y git curl openjdk-21-jdk
cd ~
git clone https://github.com/64bitt/hello-cloud-java.git
cd hello-cloud-java
javac HelloCloud.java
java HelloCloud 8088 "Local VM"
```

Screenshot 2: the clone, compile and run output.

Open a second terminal on the VM:

```bash
curl http://localhost:8088/
```

Screenshot 3: the reply. Then press Ctrl+C in the first terminal to stop it.

## 3. Create the AWS VM

In the AWS console, open EC2 and choose **Launch instance**:

| Setting | Value |
|---|---|
| Name | `hello-cloud` |
| Image | Amazon Linux 2023 |
| Instance type | a small one marked "Free tier eligible" |
| Key pair | create one, `hello-key`, `.pem` format |
| SSH (port 22) | source: My IP |
| Custom TCP, port 8088 | source: My IP |

To add the port 8088 rule, click **Edit** under Network settings, then
**Add security group rule**.

Screenshot 4: the running instance. Hide your account ID.

## 4. Run it on AWS

From the folder on your computer that holds `hello-key.pem`:

```bash
chmod 400 hello-key.pem      # Linux and macOS only
ssh -i hello-key.pem ec2-user@YOUR_EC2_IP
```

Then, on the EC2 instance:

```bash
sudo dnf install -y git java-21-amazon-corretto-devel
git clone https://github.com/64bitt/hello-cloud-java.git
cd hello-cloud-java
javac HelloCloud.java
java HelloCloud 8088 "AWS EC2"
```

Screenshot 5: the run output over SSH.

Open `http://YOUR_EC2_IP:8088/` in your browser. Use `http`, not `https`.

Screenshot 6: the browser page with the address visible.

## 5. Clean up

In EC2, select the instance, then **Instance state > Terminate instance**.

## Problems

| Problem | Fix |
|---|---|
| Browser page never loads | Check the port 8088 rule; your IP may have changed, so set it to My IP again |
| SSH times out | Same check, for the port 22 rule |
| `Permission denied (publickey)` | Use the user `ec2-user` and the right `.pem` file |
| `Address already in use` | Use another port, such as 8099; on AWS, open that port too |
| `javac: command not found` | Install the full JDK: `openjdk-21-jdk` on Mint, `java-21-amazon-corretto-devel` on AWS |
